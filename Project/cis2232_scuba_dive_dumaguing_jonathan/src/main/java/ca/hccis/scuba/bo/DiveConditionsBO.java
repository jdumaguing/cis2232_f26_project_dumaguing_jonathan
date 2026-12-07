package ca.hccis.scuba.bo;

import ca.hccis.scuba.entity.DiveConditionDay;
import ca.hccis.scuba.entity.DiveSite;
import ca.hccis.scuba.entity.ExternalApiEntity;
import ca.hccis.scuba.util.CisUtilityNetwork;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for the Dive Conditions page (A4 - external api call).
 *
 * Two Open-Meteo apis are called for the selected dive site and the results are
 * combined into one row per day:
 * <ul>
 *   <li>Marine api - daily wave values plus hourly sea temperature and ocean current
 *       which are summarized per day by this class</li>
 *   <li>Forecast api - daily air temperature, wind, gusts and weather code</li>
 * </ul>
 * A dive rating (GOOD, CAUTION, NO DIVE) is then calculated for each day.  All of
 * the attributes are also printed to the console.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
public class DiveConditionsBO {

    public static final String MARINE_URL = "https://marine-api.open-meteo.com/v1/marine";
    public static final String FORECAST_URL = "https://api.open-meteo.com/v1/forecast";

    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 7;

    //Dive ratings
    public static final String RATING_GOOD = "GOOD";
    public static final String RATING_CAUTION = "CAUTION";
    public static final String RATING_NO_DIVE = "NO DIVE";
    public static final String RATING_UNKNOWN = "UNKNOWN";

    //No dive limits
    public static final double NO_DIVE_WAVE_HEIGHT_M = 2.0;
    public static final double NO_DIVE_WIND_GUSTS_KMH = 50.0;
    public static final double NO_DIVE_CURRENT_KMH = 3.7;          //about 2 knots
    public static final int THUNDERSTORM_WEATHER_CODE = 95;

    //Caution limits
    public static final double CAUTION_WAVE_HEIGHT_M = 1.0;
    public static final double CAUTION_WIND_SPEED_KMH = 30.0;
    public static final double CAUTION_CURRENT_KMH = 1.85;         //about 1 knot
    public static final double COLD_WATER_C = 10.0;

    public static final List<DiveSite> DIVE_SITES = Arrays.asList(
            new DiveSite("CAVENDISH", "Cavendish, PEI", 46.50, -63.38),
            new DiveSite("BASIN_HEAD", "Basin Head, PEI", 46.38, -62.11),
            new DiveSite("VICTORIA", "Victoria-by-the-Sea, PEI", 46.21, -63.49),
            new DiveSite("PEGGYS_COVE", "Peggy's Cove, Nova Scotia", 44.49, -63.92),
            new DiveSite("ANILAO", "Anilao, Batangas, Philippines", 13.76, 120.88),
            new DiveSite("COZUMEL", "Cozumel, Mexico", 20.42, -86.93),
            new DiveSite("GREAT_BARRIER_REEF", "Great Barrier Reef, Australia", -16.75, 146.00));

    /**
     * Find a dive site using its key.
     *
     * @param key The dive site key
     * @return The dive site or null when not found
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static DiveSite findSite(String key) {
        for (DiveSite site : DIVE_SITES) {
            if (site.getKey().equals(key)) {
                return site;
            }
        }
        return null;
    }

    /**
     * Build the url for the marine api.  cell_selection=sea makes the api use the
     * nearest grid cell over water so coastal dive sites still get wave data.
     *
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static String buildMarineUrl(DiveSite site, int days) {
        return MARINE_URL
                + "?latitude=" + site.getLatitude()
                + "&longitude=" + site.getLongitude()
                + "&daily=wave_height_max,wave_period_max,wave_direction_dominant,swell_wave_height_max"
                + "&hourly=sea_surface_temperature,ocean_current_velocity"
                + "&timezone=auto"
                + "&forecast_days=" + days
                + "&cell_selection=sea";
    }

    /**
     * Build the url for the weather forecast api.
     *
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static String buildForecastUrl(DiveSite site, int days) {
        return FORECAST_URL
                + "?latitude=" + site.getLatitude()
                + "&longitude=" + site.getLongitude()
                + "&daily=temperature_2m_max,temperature_2m_min,wind_speed_10m_max,wind_gusts_10m_max,weather_code"
                + "&timezone=auto"
                + "&forecast_days=" + days;
    }

    /**
     * Call both apis for the dive site in the entity and fill in the output.  Any
     * problem (bad input, no network, unexpected json) is put in the error message
     * instead of stopping the application.
     *
     * @param entity The input from the form, the output is set on the same object
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static void process(ExternalApiEntity entity) {

        entity.setOutput(new ArrayList<>());
        entity.setErrorMessage(null);

        DiveSite site = findSite(entity.getInput());
        if (site == null) {
            entity.setErrorMessage("Please select a dive site.");
            return;
        }

        int days = Math.max(MIN_DAYS, Math.min(MAX_DAYS, entity.getDays()));
        entity.setDays(days);
        entity.setSiteName(site.getName());

        try {
            String marineUrl = buildMarineUrl(site, days);
            System.out.println("Marine api url: " + marineUrl);
            String marineJson = CisUtilityNetwork.connectToApi(marineUrl);
            System.out.println("Marine api json: " + marineJson);

            String forecastUrl = buildForecastUrl(site, days);
            System.out.println("Forecast api url: " + forecastUrl);
            String forecastJson = CisUtilityNetwork.connectToApi(forecastUrl);
            System.out.println("Forecast api json: " + forecastJson);

            entity.setOutput(buildConditions(entity, marineJson, forecastJson));

        } catch (IOException e) {
            entity.setErrorMessage("Could not get the dive conditions from Open-Meteo: " + e.getMessage());
        } catch (JSONException e) {
            entity.setErrorMessage("The api sent back data in an unexpected format: " + e.getMessage());
        }

        printToConsole(entity);
    }

    /**
     * Parse the json from both apis, combine them by date and rate each day.
     *
     * @param entity Gets the latitude, longitude and timezone returned by the api
     * @param marineJson Json from the marine api
     * @param forecastJson Json from the forecast api
     * @return One DiveConditionDay for each day
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static List<DiveConditionDay> buildConditions(ExternalApiEntity entity, String marineJson, String forecastJson) {

        Map<String, DiveConditionDay> byDate = parseMarine(entity, marineJson);
        mergeForecast(byDate, forecastJson);

        for (DiveConditionDay day : byDate.values()) {
            rate(day);
        }
        return new ArrayList<>(byDate.values());
    }

    /**
     * Parse the marine api json.  The daily arrays are matched by index with the
     * daily time array.  The hourly sea temperature is averaged per day and the
     * hourly ocean current keeps the highest value per day.
     *
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static Map<String, DiveConditionDay> parseMarine(ExternalApiEntity entity, String json) {

        JSONObject root = new JSONObject(json);
        entity.setApiLatitude(root.getDouble("latitude"));
        entity.setApiLongitude(root.getDouble("longitude"));
        entity.setTimezone(root.getString("timezone"));

        Map<String, DiveConditionDay> byDate = new LinkedHashMap<>();

        JSONObject daily = root.getJSONObject("daily");
        JSONArray dates = daily.getJSONArray("time");
        for (int i = 0; i < dates.length(); i++) {
            DiveConditionDay day = new DiveConditionDay();
            day.setDate(dates.getString(i));
            day.setWaveHeightMax(getDouble(daily, "wave_height_max", i));
            day.setWavePeriodMax(getDouble(daily, "wave_period_max", i));
            Double direction = getDouble(daily, "wave_direction_dominant", i);
            day.setWaveDirectionDominant(direction == null ? null : (int) Math.round(direction));
            day.setSwellWaveHeightMax(getDouble(daily, "swell_wave_height_max", i));
            byDate.put(day.getDate(), day);
        }

        //Summarize the hourly values for each day.
        JSONObject hourly = root.getJSONObject("hourly");
        JSONArray times = hourly.getJSONArray("time");
        Map<String, double[]> sstTotals = new LinkedHashMap<>();   //date -> {sum, count}

        for (int i = 0; i < times.length(); i++) {
            String date = times.getString(i).substring(0, 10);
            DiveConditionDay day = byDate.get(date);
            if (day == null) {
                continue;
            }

            Double sst = getDouble(hourly, "sea_surface_temperature", i);
            if (sst != null) {
                double[] totals = sstTotals.computeIfAbsent(date, d -> new double[2]);
                totals[0] += sst;
                totals[1]++;
            }

            Double current = getDouble(hourly, "ocean_current_velocity", i);
            if (current != null
                    && (day.getOceanCurrentVelocityMax() == null || current > day.getOceanCurrentVelocityMax())) {
                day.setOceanCurrentVelocityMax(current);
            }
        }

        for (Map.Entry<String, double[]> entry : sstTotals.entrySet()) {
            double[] totals = entry.getValue();
            byDate.get(entry.getKey()).setSeaSurfaceTemperatureAvg(round(totals[0] / totals[1], 1));
        }

        return byDate;
    }

    /**
     * Parse the forecast api json and add the values to the matching day.
     *
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static void mergeForecast(Map<String, DiveConditionDay> byDate, String json) {

        JSONObject daily = new JSONObject(json).getJSONObject("daily");
        JSONArray dates = daily.getJSONArray("time");

        for (int i = 0; i < dates.length(); i++) {
            String date = dates.getString(i);
            DiveConditionDay day = byDate.get(date);
            if (day == null) {
                //The forecast has a day the marine api did not send back.
                day = new DiveConditionDay();
                day.setDate(date);
                byDate.put(date, day);
            }
            day.setAirTemperatureMax(getDouble(daily, "temperature_2m_max", i));
            day.setAirTemperatureMin(getDouble(daily, "temperature_2m_min", i));
            day.setWindSpeedMax(getDouble(daily, "wind_speed_10m_max", i));
            day.setWindGustsMax(getDouble(daily, "wind_gusts_10m_max", i));
            Double code = getDouble(daily, "weather_code", i);
            day.setWeatherCode(code == null ? null : code.intValue());
            day.setWeatherDescription(describeWeatherCode(day.getWeatherCode()));
        }
    }

    /**
     * Calculate the dive rating for a day.  The worst condition decides the rating
     * and every condition found is listed in the reason.
     *
     * @param day The day to rate
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static void rate(DiveConditionDay day) {

        if (day.getWaveHeightMax() == null && day.getWindSpeedMax() == null) {
            day.setDiveRating(RATING_UNKNOWN);
            day.setRatingReason("No wave or wind data for this day");
            return;
        }

        List<String> noDive = new ArrayList<>();
        List<String> caution = new ArrayList<>();

        Double wave = day.getWaveHeightMax();
        if (wave != null && wave >= NO_DIVE_WAVE_HEIGHT_M) {
            noDive.add("rough seas (" + wave + " m waves)");
        } else if (wave != null && wave >= CAUTION_WAVE_HEIGHT_M) {
            caution.add("moderate waves (" + wave + " m)");
        }

        Double gusts = day.getWindGustsMax();
        if (gusts != null && gusts >= NO_DIVE_WIND_GUSTS_KMH) {
            noDive.add("strong gusts (" + gusts + " km/h)");
        }

        Double wind = day.getWindSpeedMax();
        if (wind != null && wind >= CAUTION_WIND_SPEED_KMH) {
            caution.add("windy (" + wind + " km/h)");
        }

        Double current = day.getOceanCurrentVelocityMax();
        if (current != null && current >= NO_DIVE_CURRENT_KMH) {
            noDive.add("strong current (" + current + " km/h)");
        } else if (current != null && current >= CAUTION_CURRENT_KMH) {
            caution.add("noticeable current (" + current + " km/h)");
        }

        if (day.getWeatherCode() != null && day.getWeatherCode() >= THUNDERSTORM_WEATHER_CODE) {
            noDive.add("thunderstorm");
        }

        Double sst = day.getSeaSurfaceTemperatureAvg();
        if (sst != null && sst < COLD_WATER_C) {
            caution.add("cold water (" + sst + " C) - drysuit needed");
        }

        if (!noDive.isEmpty()) {
            day.setDiveRating(RATING_NO_DIVE);
            noDive.addAll(caution);
            day.setRatingReason(capitalize(String.join(", ", noDive)));
        } else if (!caution.isEmpty()) {
            day.setDiveRating(RATING_CAUTION);
            day.setRatingReason(capitalize(String.join(", ", caution)));
        } else {
            day.setDiveRating(RATING_GOOD);
            day.setRatingReason("Calm conditions");
        }
    }

    /**
     * Describe a WMO weather code returned by the forecast api.
     *
     * @param code The weather code
     * @return Description of the weather
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static String describeWeatherCode(Integer code) {
        if (code == null) {
            return "No data";
        }
        switch (code) {
            case 0: return "Clear sky";
            case 1: return "Mainly clear";
            case 2: return "Partly cloudy";
            case 3: return "Overcast";
            case 45: case 48: return "Fog";
            case 51: case 53: case 55: return "Drizzle";
            case 56: case 57: return "Freezing drizzle";
            case 61: case 63: case 65: return "Rain";
            case 66: case 67: return "Freezing rain";
            case 71: case 73: case 75: return "Snow";
            case 77: return "Snow grains";
            case 80: case 81: case 82: return "Rain showers";
            case 85: case 86: return "Snow showers";
            case 95: return "Thunderstorm";
            case 96: case 99: return "Thunderstorm with hail";
            default: return "Weather code " + code;
        }
    }

    /**
     * Print all of the attributes from the api call to the console.
     *
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static void printToConsole(ExternalApiEntity entity) {
        System.out.println("==================== DIVE CONDITIONS ====================");
        System.out.println("Dive site:       " + entity.getSiteName());
        System.out.println("Api latitude:    " + entity.getApiLatitude());
        System.out.println("Api longitude:   " + entity.getApiLongitude());
        System.out.println("Timezone:        " + entity.getTimezone());
        System.out.println("Days requested:  " + entity.getDays());
        if (entity.getErrorMessage() != null) {
            System.out.println("Error:           " + entity.getErrorMessage());
        }
        for (DiveConditionDay day : entity.getOutput()) {
            System.out.println("---------------------------------------------------------");
            System.out.println("Date:                     " + day.getDate());
            System.out.println("Wave height max (m):      " + show(day.getWaveHeightMax()));
            System.out.println("Wave period max (s):      " + show(day.getWavePeriodMax()));
            System.out.println("Wave direction (deg):     " + show(day.getWaveDirectionDominant()));
            System.out.println("Swell height max (m):     " + show(day.getSwellWaveHeightMax()));
            System.out.println("Sea temperature avg (C):  " + show(day.getSeaSurfaceTemperatureAvg()));
            System.out.println("Ocean current max (km/h): " + show(day.getOceanCurrentVelocityMax()));
            System.out.println("Air temperature (C):      " + show(day.getAirTemperatureMin()) + " to " + show(day.getAirTemperatureMax()));
            System.out.println("Wind max (km/h):          " + show(day.getWindSpeedMax()));
            System.out.println("Wind gusts max (km/h):    " + show(day.getWindGustsMax()));
            System.out.println("Weather:                  " + day.getWeatherDescription() + " (code " + show(day.getWeatherCode()) + ")");
            System.out.println("Dive rating:              " + day.getDiveRating());
            System.out.println("Reason:                   " + day.getRatingReason());
        }
        System.out.println("=========================================================");
    }

    /**
     * Get a value from an array in the json object.  Returns null when the array
     * is missing, too short or the value is null (for example no wave data on land).
     */
    private static Double getDouble(JSONObject parent, String arrayName, int index) {
        if (!parent.has(arrayName)) {
            return null;
        }
        JSONArray values = parent.getJSONArray(arrayName);
        if (index >= values.length() || values.isNull(index)) {
            return null;
        }
        return values.getDouble(index);
    }

    private static double round(double value, int places) {
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }

    private static String show(Object value) {
        return value == null ? "No data" : value.toString();
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}

package ca.hccis.scuba.entity;

/**
 * The dive conditions for one day.  The values come from two apis:
 * <ul>
 *   <li>Open-Meteo Marine api - waves, swell, sea surface temperature and ocean current</li>
 *   <li>Open-Meteo Forecast api - air temperature, wind, gusts and weather code</li>
 * </ul>
 * A value is null when the api did not have data for that day.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
public class DiveConditionDay {

    private String date;

    //Marine api (daily values)
    private Double waveHeightMax;
    private Double wavePeriodMax;
    private Integer waveDirectionDominant;
    private Double swellWaveHeightMax;

    //Marine api (calculated from the hourly values)
    private Double seaSurfaceTemperatureAvg;
    private Double oceanCurrentVelocityMax;

    //Forecast api (daily values)
    private Double airTemperatureMax;
    private Double airTemperatureMin;
    private Double windSpeedMax;
    private Double windGustsMax;
    private Integer weatherCode;
    private String weatherDescription;

    //Calculated by the application
    private String diveRating;
    private String ratingReason;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Double getWaveHeightMax() {
        return waveHeightMax;
    }

    public void setWaveHeightMax(Double waveHeightMax) {
        this.waveHeightMax = waveHeightMax;
    }

    public Double getWavePeriodMax() {
        return wavePeriodMax;
    }

    public void setWavePeriodMax(Double wavePeriodMax) {
        this.wavePeriodMax = wavePeriodMax;
    }

    public Integer getWaveDirectionDominant() {
        return waveDirectionDominant;
    }

    public void setWaveDirectionDominant(Integer waveDirectionDominant) {
        this.waveDirectionDominant = waveDirectionDominant;
    }

    public Double getSwellWaveHeightMax() {
        return swellWaveHeightMax;
    }

    public void setSwellWaveHeightMax(Double swellWaveHeightMax) {
        this.swellWaveHeightMax = swellWaveHeightMax;
    }

    public Double getSeaSurfaceTemperatureAvg() {
        return seaSurfaceTemperatureAvg;
    }

    public void setSeaSurfaceTemperatureAvg(Double seaSurfaceTemperatureAvg) {
        this.seaSurfaceTemperatureAvg = seaSurfaceTemperatureAvg;
    }

    public Double getOceanCurrentVelocityMax() {
        return oceanCurrentVelocityMax;
    }

    public void setOceanCurrentVelocityMax(Double oceanCurrentVelocityMax) {
        this.oceanCurrentVelocityMax = oceanCurrentVelocityMax;
    }

    public Double getAirTemperatureMax() {
        return airTemperatureMax;
    }

    public void setAirTemperatureMax(Double airTemperatureMax) {
        this.airTemperatureMax = airTemperatureMax;
    }

    public Double getAirTemperatureMin() {
        return airTemperatureMin;
    }

    public void setAirTemperatureMin(Double airTemperatureMin) {
        this.airTemperatureMin = airTemperatureMin;
    }

    public Double getWindSpeedMax() {
        return windSpeedMax;
    }

    public void setWindSpeedMax(Double windSpeedMax) {
        this.windSpeedMax = windSpeedMax;
    }

    public Double getWindGustsMax() {
        return windGustsMax;
    }

    public void setWindGustsMax(Double windGustsMax) {
        this.windGustsMax = windGustsMax;
    }

    public Integer getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(Integer weatherCode) {
        this.weatherCode = weatherCode;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public String getDiveRating() {
        return diveRating;
    }

    public void setDiveRating(String diveRating) {
        this.diveRating = diveRating;
    }

    public String getRatingReason() {
        return ratingReason;
    }

    public void setRatingReason(String ratingReason) {
        this.ratingReason = ratingReason;
    }

    @Override
    public String toString() {
        return "DiveConditionDay{" +
                "date='" + date + '\'' +
                ", waveHeightMax=" + waveHeightMax +
                ", wavePeriodMax=" + wavePeriodMax +
                ", waveDirectionDominant=" + waveDirectionDominant +
                ", swellWaveHeightMax=" + swellWaveHeightMax +
                ", seaSurfaceTemperatureAvg=" + seaSurfaceTemperatureAvg +
                ", oceanCurrentVelocityMax=" + oceanCurrentVelocityMax +
                ", airTemperatureMax=" + airTemperatureMax +
                ", airTemperatureMin=" + airTemperatureMin +
                ", windSpeedMax=" + windSpeedMax +
                ", windGustsMax=" + windGustsMax +
                ", weatherCode=" + weatherCode +
                ", weatherDescription='" + weatherDescription + '\'' +
                ", diveRating='" + diveRating + '\'' +
                ", ratingReason='" + ratingReason + '\'' +
                '}';
    }
}

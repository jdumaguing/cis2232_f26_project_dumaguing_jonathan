package info.hccis.main;

import com.google.gson.Gson;
import info.hccis.model.jpa.DivePlan;
import info.hccis.student.util.CisUtility;
import info.hccis.student.util.UtilityRest;
import info.hccis.student.util.UtilityRest.RestResponse;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Client application which uses the Dive Plan REST services.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class Controller {

    final public static String MENU = "\nMain Menu \nA) Add\n"
            + "U) Update\n"
            + "V) View\n"
            + "D) Delete\n"
            + "X) eXit";

    final public static String URL_STRING = "http://localhost:8080/api/DivePlanService/v1/divePlans";

    private static final Gson gson = new Gson();

    public static void main(String[] args) {

        String option;
        do {
            System.out.println(MENU);
            option = CisUtility.getInputString("Option").toUpperCase();

            switch (option) {
                case "A":
                    add();
                    break;
                case "U":
                    update();
                    break;
                case "V":
                    view();
                    break;
                case "D":
                    delete();
                    break;
                case "X":
                    System.out.println("Goodbye");
                    break;
                default:
                    System.out.println("Invalid option");
            }
        } while (!option.equals("X"));
    }

    /**
     * Add a new dive plan using POST.
     */
    private static void add() {
        DivePlan divePlan = new DivePlan();
        divePlan.setDiverName(CisUtility.getInputString("Diver name"));
        divePlan.setHeightCm(CisUtility.getInputDouble("Height (cm, 100-250)"));
        divePlan.setWeightKg(CisUtility.getInputDouble("Weight (kg, 30-250)"));
        divePlan.setGender(CisUtility.getInputString("Gender (MALE/FEMALE)").toUpperCase());
        divePlan.setAgeGroup(CisUtility.getInputString("Age group (AGE_10S, AGE_20S, AGE_30S, AGE_40S, AGE_50S_PLUS)").toUpperCase());
        divePlan.setTargetDepthMeters(CisUtility.getInputDouble("Target depth (m, 1-40)"));
        divePlan.setPlannedTimeMinutes(CisUtility.getInputDouble("Planned time (min, 1-240)"));
        divePlan.setDiveScenario(CisUtility.getInputString("Dive scenario (DRIFT, CAVE_WRECK, COUNTER_CURRENT)").toUpperCase());

        System.out.println("Url=" + URL_STRING);
        RestResponse response = UtilityRest.add(URL_STRING, divePlan);
        showSavedOrErrors(response, "Added new dive plan:");
    }

    /**
     * Update a dive plan using PUT.  Press enter to keep the current value.
     */
    private static void update() {
        int id = CisUtility.getInputInt("Dive id to update");
        RestResponse found = UtilityRest.get(URL_STRING + "/" + id);

        if (found.statusCode != 200 || found.body.isEmpty()) {
            System.out.println("No dive plan found with dive id " + id);
            return;
        }

        DivePlan divePlan = gson.fromJson(found.body, DivePlan.class);
        divePlan.display();
        System.out.println("Press enter to keep the current value.");

        divePlan.setDiverName(CisUtility.getInputString("Diver name", divePlan.getDiverName()));
        divePlan.setHeightCm(CisUtility.getInputDouble("Height (cm)", divePlan.getHeightCm()));
        divePlan.setWeightKg(CisUtility.getInputDouble("Weight (kg)", divePlan.getWeightKg()));
        divePlan.setGender(CisUtility.getInputString("Gender", divePlan.getGender()).toUpperCase());
        divePlan.setAgeGroup(CisUtility.getInputString("Age group", divePlan.getAgeGroup()).toUpperCase());
        divePlan.setTargetDepthMeters(CisUtility.getInputDouble("Target depth (m)", divePlan.getTargetDepthMeters()));
        divePlan.setPlannedTimeMinutes(CisUtility.getInputDouble("Planned time (min)", divePlan.getPlannedTimeMinutes()));
        divePlan.setDiveScenario(CisUtility.getInputString("Dive scenario", divePlan.getDiveScenario()).toUpperCase());

        String url = URL_STRING + "/" + id;
        System.out.println("Url=" + url);
        RestResponse response = UtilityRest.update(url, divePlan);
        showSavedOrErrors(response, "Updated dive plan:");
    }

    /**
     * View all the dive plans using GET.
     */
    private static void view() {
        System.out.println("Url=" + URL_STRING);
        RestResponse response = UtilityRest.get(URL_STRING);

        if (!response.isSuccess()) {
            System.out.println("Error " + response.statusCode + " " + response.body);
            return;
        }

        JSONArray jsonArray = new JSONArray(response.body);
        if (jsonArray.length() > 0) {
            System.out.println("Here are the rows");
            for (int currentIndex = 0; currentIndex < jsonArray.length(); currentIndex++) {
                DivePlan current = gson.fromJson(jsonArray.getJSONObject(currentIndex).toString(), DivePlan.class);
                current.display();
            }
        } else {
            System.out.println("No rows found");
        }
    }

    /**
     * Delete a dive plan using DELETE.
     */
    private static void delete() {
        int id = CisUtility.getInputInt("Dive id to delete");
        String url = URL_STRING + "/" + id;
        System.out.println("Url=" + url);
        RestResponse response = UtilityRest.delete(url);

        if (response.statusCode == 204) {
            System.out.println("Deleted dive plan " + id);
        } else if (response.statusCode == 404) {
            System.out.println("No dive plan found with dive id " + id);
        } else {
            System.out.println("Error " + response.statusCode + " " + response.body);
        }
    }

    /**
     * Show the saved dive plan, or the validation errors for a 400 Bad Request.
     * The Spring validation errors are one message for each field and the business
     * validation errors are a list of messages.
     */
    private static void showSavedOrErrors(RestResponse response, String successMessage) {
        if (response.isSuccess()) {
            System.out.println(successMessage);
            gson.fromJson(response.body, DivePlan.class).display();
        } else if (response.statusCode == 400) {
            System.out.println("400 Bad Request - the dive plan was not saved:");
            JSONObject errors = new JSONObject(response.body);
            for (String field : errors.keySet()) {
                Object value = errors.get(field);
                if (value instanceof JSONArray) {
                    JSONArray messages = (JSONArray) value;
                    for (int i = 0; i < messages.length(); i++) {
                        System.out.println("  " + messages.getString(i));
                    }
                } else {
                    System.out.println("  " + field + ": " + value);
                }
            }
        } else {
            System.out.println("Error " + response.statusCode + " " + response.body);
        }
    }
}

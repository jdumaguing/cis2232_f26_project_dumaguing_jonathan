package ca.hccis.scuba.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity class to hold the attributes of the external api call.  The input is the
 * dive site and the number of days.  The output is the dive conditions for each
 * day plus some details returned by the api.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
public class ExternalApiEntity {

    //Input
    private String input;
    private int days = 3;

    //Output
    private String siteName;
    private Double apiLatitude;
    private Double apiLongitude;
    private String timezone;
    private List<DiveConditionDay> output = new ArrayList<>();
    private String errorMessage;

    /**
     * Input is the key of the dive site (same name as the class example).
     */
    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public Double getApiLatitude() {
        return apiLatitude;
    }

    public void setApiLatitude(Double apiLatitude) {
        this.apiLatitude = apiLatitude;
    }

    public Double getApiLongitude() {
        return apiLongitude;
    }

    public void setApiLongitude(Double apiLongitude) {
        this.apiLongitude = apiLongitude;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public List<DiveConditionDay> getOutput() {
        return output;
    }

    public void setOutput(List<DiveConditionDay> output) {
        this.output = output;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

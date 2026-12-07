package ca.hccis.scuba.entity;

/**
 * A dive site which can be picked on the Dive Conditions page.  The latitude and
 * longitude are sent to the Open-Meteo apis.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
public class DiveSite {

    private final String key;
    private final String name;
    private final double latitude;
    private final double longitude;

    public DiveSite(String key, String name, double latitude, double longitude) {
        this.key = key;
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}

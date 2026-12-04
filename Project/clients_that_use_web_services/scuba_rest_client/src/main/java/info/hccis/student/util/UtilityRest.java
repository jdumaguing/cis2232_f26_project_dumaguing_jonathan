package info.hccis.student.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;

/**
 * Methods used by the client to call the REST web services.
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
public class UtilityRest {

    /**
     * Holds the http status code and the body sent back by the service.
     */
    public static class RestResponse {
        public final int statusCode;
        public final String body;

        public RestResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }
    }

    /**
     * Call the service using GET.
     *
     * @param urlString The url of the service
     * @return The status code and body
     */
    public static RestResponse get(String urlString) {
        return send("GET", urlString, null);
    }

    /**
     * Call the service using POST to add an object.
     *
     * @param urlString The url of the service
     * @param objectIn The object to send as json
     * @return The status code and body
     */
    public static RestResponse add(String urlString, Object objectIn) {
        return send("POST", urlString, new Gson().toJson(objectIn));
    }

    /**
     * Call the service using PUT to update an object.
     *
     * @param urlString The url of the service including the id
     * @param objectIn The object to send as json
     * @return The status code and body
     */
    public static RestResponse update(String urlString, Object objectIn) {
        return send("PUT", urlString, new Gson().toJson(objectIn));
    }

    /**
     * Call the service using DELETE.
     *
     * @param urlString The url of the service including the id
     * @return The status code and body
     */
    public static RestResponse delete(String urlString) {
        return send("DELETE", urlString, null);
    }

    /**
     * Send the request and read the response.  The error stream is read when the
     * service sends back an error code (for example the 400 validation errors).
     *
     * @param method GET, POST, PUT or DELETE
     * @param urlString The url of the service
     * @param json The json to send, or null
     * @return The status code and body
     */
    private static RestResponse send(String method, String urlString, String json) {

        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) URI.create(urlString).toURL().openConnection();
            conn.setRequestMethod(method);
            conn.setRequestProperty("Accept", "application/json");

            if (json != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            }

            int status = conn.getResponseCode();
            InputStream stream = status < 400 ? conn.getInputStream() : conn.getErrorStream();
            return new RestResponse(status, read(stream));

        } catch (IOException e) {
            System.out.println("Could not connect to " + urlString + " - is the web application running?");
            return new RestResponse(-1, e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String read(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}

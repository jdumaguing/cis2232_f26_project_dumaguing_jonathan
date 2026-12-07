package ca.hccis.scuba.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

/**
 * Network utility used to call an external api and get the json back.
 *
 * @author Jonathan Dumaguing
 * @since 20261207
 */
public class CisUtilityNetwork {

    private static final int TIMEOUT_MS = 10000;

    /**
     * Connect to the api using GET and return the response body.
     *
     * @param urlString The full url including the query parameters
     * @return The json returned by the api
     * @throws IOException when the api can not be reached or sends back an error code
     * @author Jonathan Dumaguing
     * @since 20261207
     */
    public static String connectToApi(String urlString) throws IOException {

        HttpURLConnection conn = (HttpURLConnection) URI.create(urlString).toURL().openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);

            int status = conn.getResponseCode();
            InputStream stream = status < 400 ? conn.getInputStream() : conn.getErrorStream();
            String body = read(stream);

            if (status >= 400) {
                throw new IOException("Api returned http " + status + ": " + body);
            }
            return body;
        } finally {
            conn.disconnect();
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

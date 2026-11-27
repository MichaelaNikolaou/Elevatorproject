package gr.aueb.elevators.ui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class RequestClient {

    private final HttpClient http;
    private final String centralUrl;

    // Remember the address of the central controller, e.g. http://localhost:8000
    public RequestClient(String centralUrl) {
        this.centralUrl = centralUrl;

        // Build the HTTP client with a short connection timeout
        HttpClient.Builder builder = HttpClient.newBuilder();
        builder.connectTimeout(Duration.ofSeconds(1));
        http = builder.build();
    }

    // Sends a trip request to the central controller.
    // Returns the response body, or null if the request failed.
    public String sendRequest(int from, int to) {
        // Build the JSON text, e.g. {"from":0,"to":5}
        String body = "{\"from\":" + from + ",\"to\":" + to + "}";

        try {
            // Prepare the POST request to /request
            HttpRequest.Builder builder = HttpRequest.newBuilder();
            builder.uri(URI.create(centralUrl + "/request"));
            builder.timeout(Duration.ofSeconds(2));
            builder.header("Content-Type", "application/json");
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
            HttpRequest request = builder.build();

            // Send it and wait for the answer
            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString());

            // Give back the answer text
            return response.body();
        } catch (Exception e) {
            // The central controller is not reachable or the request failed
            return null;
        }
    }
}

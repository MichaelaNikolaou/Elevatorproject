package gr.aueb.elevators.ui;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RequestClient {

    private final HttpClient http;
    private final String centralUrl;

    // Remember the address of the central controller, e.g. http://localhost:8000
    public RequestClient(String centralUrl) {
        this.centralUrl = centralUrl;
        this.http = HttpClient.newHttpClient();
    }

    // Sends a trip request (from floor, to floor) to the central controller.
    // Returns the answer as text, or null if something went wrong.
    public String sendRequest(int from, int to) {
        // Step 1: build the JSON text, e.g. {"from":0,"to":5}
        String body = "{\"from\":" + from + ",\"to\":" + to + "}";

        try {
            // Step 2: prepare the POST request to /request
            HttpRequest.Builder builder = HttpRequest.newBuilder();
            builder.uri(URI.create(centralUrl + "/request"));
            builder.header("Content-Type", "application/json");
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
            HttpRequest request = builder.build();

            // Step 3: send it and wait for the answer
            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString());

            // Step 4: give back the answer text
            return response.body();
        } catch (Exception e) {
            // The central controller is not reachable
            return null;
        }
    }
}

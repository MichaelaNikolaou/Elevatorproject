package gr.aueb.elevators.elevator.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Sends events (PICKED_UP, DROPPED_OFF) to the evaluation system: POST /events
public class EvaluationClient {

    private final HttpClient http;
    private final String baseUrl;   // e.g. http://localhost:7000

    public EvaluationClient(String baseUrl) {
        this.baseUrl = baseUrl;
        HttpClient.Builder builder = HttpClient.newBuilder();
        // If it can not connect in 1 second, it gives up.
        builder.connectTimeout(Duration.ofSeconds(1));
        http = builder.build();
    }

    // Sends one event. We do not wait for the answer, so the elevator never gets slow.
    public void sendEvent(int requestId, String elevator, String type, int floor) {
        String body = JsonUtil.eventToJson(requestId, elevator, type, floor, System.currentTimeMillis());

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder();
            builder.uri(URI.create(baseUrl + "/events"));
            builder.timeout(Duration.ofSeconds(2));
            builder.header("Content-Type", "application/json");
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
            HttpRequest request = builder.build();

            // sendAsync: send it and continue immediately. The answer is ignored.
            http.sendAsync(request, HttpResponse.BodyHandlers.discarding());

        } catch (Exception e) {
            // The evaluation system is not running: the elevator keeps working anyway.
        }
    }
}


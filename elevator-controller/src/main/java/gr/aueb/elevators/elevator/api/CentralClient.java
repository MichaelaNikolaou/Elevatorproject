package gr.aueb.elevators.elevator.api;

import gr.aueb.elevators.elevator.logic.Elevator;
import gr.aueb.elevators.elevator.model.CabinStatus;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

// Talks to the central controller: POST /elevators/{id}/status
// The first report is also how the elevator "registers" itself.
public class CentralClient {

    private final HttpClient http;
    private final String baseUrl;   // e.g. http://localhost:8000

    public CentralClient(String baseUrl) {
        this.baseUrl = baseUrl;
        HttpClient.Builder builder = HttpClient.newBuilder();
        // If it can not connect in 1 second, it gives up.
        builder.connectTimeout(Duration.ofSeconds(1));
        http = builder.build();
    }

    // Sends the status of the elevator. Returns true if the central controller answered 200.
    public boolean sendStatus(CabinStatus status) {
        String body = JsonUtil.statusToJson(status);

        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder();
            builder.uri(URI.create(baseUrl + "/elevators/" + status.getId() + "/status"));
            builder.timeout(Duration.ofSeconds(2));
            builder.header("Content-Type", "application/json");
            builder.POST(HttpRequest.BodyPublishers.ofString(body));
            HttpRequest request = builder.build();

            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;

        } catch (Exception e) {
            // The central controller did not answer. We will try again at the next report.
            return false;
        }
    }

    // Starts a thread that sends the status again and again (the agreement says every 300 ms).
    public void startReporting(Elevator elevator, int periodMs) {
        Thread reporter = new Thread(() -> {
            while (true) {
                sendStatus(elevator.getStatus());
                try {
                    Thread.sleep(periodMs);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        reporter.setDaemon(true);   // it stops when the program stops
        reporter.setName("status-reporter");
        reporter.start();
    }
}


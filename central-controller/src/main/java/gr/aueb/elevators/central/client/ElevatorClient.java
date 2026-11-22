package gr.aueb.elevators.central.client;

import gr.aueb.elevators.central.model.ElevatorStatus;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ElevatorClient {

    // The tool that sends HTTP requests to the elevators.
    private final HttpClient http;

    // The constructor runs once, when we write: new ElevatorClient()
    public ElevatorClient() {
        HttpClient.Builder builder = HttpClient.newBuilder();
        // If it can not connect in 1 second, it gives up.
        builder.connectTimeout(Duration.ofSeconds(1));
        http = builder.build();
    }

    // Sends a command to one elevator.
    // Returns true if the elevator accepted it (answer 200), otherwise false.
    public boolean send(ElevatorStatus elevator, int requestId, int from, int to) {

        // The message in JSON form, e.g. {"requestId":1,"from":0,"to":5}
        String body = "{\"requestId\":" + requestId + ",\"from\":" + from + ",\"to\":" + to + "}";

        try {
            // An empty form for the request.
            HttpRequest.Builder builder = HttpRequest.newBuilder();

            // The address: the elevator's url + "/command"
            builder.uri(URI.create(elevator.getUrl() + "/command"));
            // If there is no answer in 2 seconds, give up.
            builder.timeout(Duration.ofSeconds(2));
            // Tell the elevator that the content is JSON.
            builder.header("Content-Type", "application/json");
            // Send it with POST, with the JSON text inside.
            builder.POST(HttpRequest.BodyPublishers.ofString(body));

            // Seal the form: now the request is ready.
            HttpRequest request = builder.build();

            // Send the request and wait for the answer.
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            // The code 200 means "I accepted the command".
            return response.statusCode() == 200;

        } catch (Exception e) {
            // The elevator did not answer, or the address is wrong.
            return false;
        }
    }
}

package gr.aueb.elevators.evaluation.client;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gr.aueb.elevators.evaluation.scenario.PassengerRequest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Επικοινωνεί με το κεντρικό σύστημα ελέγχου μέσω REST, 
 * σύμφωνα με τη συμφωνημένη διεπαφή
 * POST/request: στέλνει έναν επιβάτη, παίρνει requestId και ανεκλυστήρα
 * GET/config: παίρνει τις ρυθμίσεις (ανελκυστήρα, όροφοι, στρατηγική)
 */
public class CentralClient {
    private final String baseUrl;
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public CentralClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    /**Στέλνει έναν επιβάτη στο κεντρικό και επιστρέφει την απάντηση */
    public RequestResult sendRequest(PassengerRequest passenger) throws IOException, InterruptedException {
        String json = "{\"from\":" + passenger.from() + ",\"to\":" + passenger.to() + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/request"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        checkResponse(response);

        // JSON -> Java με το Jackson
        return mapper.readValue(response.body(), RequestResult.class);
    }

    /**Ζητάει από το κεντρικό τις τρέχουσες ρυθμίσεις. */
    public CentralConfig getConfig() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/config"))
                .GET()
                .build();   

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        checkResponse(response);

        return mapper.readValue(response.body(), CentralConfig.class);
    }
    /** Επιστρέφει true αν το κεντρικό απαντάει */
    public boolean isAlive() {
        try {
            getConfig();
            return true;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }

    /** Αν ο κωδικός δεν είναι 200, πετάει σφάλμα με το μήνυμα του κεντρικού */
    private void checkResponse(HttpResponse<String> response) throws IOException {
        int code = response.statusCode();
        if (code == 200) {
            return;
        }
        String message = response.body();
        try {
            JsonNode body = mapper.readTree(response.body());
            if (body.has("error")) {
                message = body.get("error").asText();
            }
        } catch (Exception ignored) {
            //Αν το σώμα δεν είναι JSON, κρατάμε το κείμενο όπως είναι
        }
        if (code == 503) {
            throw new IOException("Κανένας ανελκυστήρας διαθέσιμός:" + message);
        }
        throw new IOException("Το κεντρικό απάντησε  " + code +": " + message);
    }
}

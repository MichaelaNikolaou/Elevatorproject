package gr.aueb.elevators.central.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.registry.ElevatorRegistry;
import gr.aueb.elevators.central.service.CentralService;

// Κλάση test για την CentralServer.
// Ξεκινάει τον πραγματικό server και του στέλνει πραγματικά μηνύματα HTTP.
public class CentralServerTest {

    // Ο "αποστολέας" μηνυμάτων HTTP (έτοιμος στη Java)
    private static HttpClient client = HttpClient.newHttpClient();

    // Διαβάζει το JSON των απαντήσεων
    private static ObjectMapper mapper = new ObjectMapper();

    private CentralServer server;
    private HttpServer fakeElevator;
    private String base;           // π.χ. "http://localhost:54321"
    private String fakeElevatorUrl; // η διεύθυνση του ψεύτικου ανελκυστήρα

    // Τρέχει ΠΡΙΝ από ΚΑΘΕ τεστ: καινούριος server, άδειο registry, αρχικές ρυθμίσεις.
    // Θύρα 0 σημαίνει "δώσε μου μια ελεύθερη θύρα".
    @BeforeEach
    public void startServers() throws IOException {
        // Ψεύτικος ανελκυστήρας: δέχεται κάθε εντολή /command με 200
        fakeElevator = HttpServer.create(new InetSocketAddress(0), 0);
        fakeElevator.createContext("/command", exchange -> {
            byte[] ok = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, ok.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(ok);
            }
        });
        fakeElevator.start();
        fakeElevatorUrl = "http://localhost:" + fakeElevator.getAddress().getPort();

        // Κτίριο με 5 ανελκυστήρες και 30 ορόφους (0 έως 29)
        CentralService service = new CentralService(new ElevatorRegistry(), Config.defaults(), new ElevatorClient());
        server = new CentralServer(service);
        server.start(0);
        base = "http://localhost:" + server.getPort();
    }

    // Τρέχει ΜΕΤΑ από ΚΑΘΕ τεστ: σταματάει και τους δύο servers
    @AfterEach
    public void stopServers() {
        server.stop();
        fakeElevator.stop(0);
    }

    // Στέλνει GET και επιστρέφει την απάντηση
    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Στέλνει POST με κείμενο JSON και επιστρέφει την απάντηση
    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Στέλνει PUT με κείμενο JSON και επιστρέφει την απάντηση
    private HttpResponse<String> put(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + path))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Διαβάζει το κείμενο της απάντησης ως JSON
    private JsonNode json(HttpResponse<String> response) throws Exception {
        return mapper.readTree(response.body());
    }

    // Φτιάχνει το JSON της κατάστασης ενός ανελκυστήρα.
    // Όλοι έχουν τη διεύθυνση του ψεύτικου ανελκυστήρα, που λέει πάντα "OK".
    private String status(String id, int floor) {
        return "{\"id\":\"" + id + "\",\"url\":\"" + fakeElevatorUrl + "\",\"floor\":" + floor
                + ",\"direction\":\"IDLE\",\"state\":\"IDLE\",\"load\":0,\"capacity\":8}";
    }

    // ================= GET /config και PUT /config =================

    @Test
    public void getConfigReturnsSettings() throws Exception {
        HttpResponse<String> response = get("/config");

        assertEquals(200, response.statusCode());
        assertEquals(5, json(response).get("elevators").asInt());
        assertEquals(30, json(response).get("floors").asInt());
        assertEquals("nearest", json(response).get("strategy").asText());
        assertTrue(response.headers().firstValue("Content-Type").get().contains("application/json"));
    }

    @Test
    public void putConfigChangesSettings() throws Exception {
        HttpResponse<String> response = put("/config",
                "{\"elevators\":6,\"floors\":40,\"strategy\":\"nearest\"}");

        assertEquals(200, response.statusCode());
        assertEquals(40, json(response).get("floors").asInt());

        // Το GET δείχνει πλέον τις νέες ρυθμίσεις.
        // Δεν χρειάζεται επαναφορά: το επόμενο τεστ έχει δικό του, καινούριο server.
        assertEquals(40, json(get("/config")).get("floors").asInt());
    }

    @Test
    public void putConfigWithWrongValuesReturns400() throws Exception {
        HttpResponse<String> response = put("/config",
                "{\"elevators\":5,\"floors\":500,\"strategy\":\"nearest\"}");

        assertEquals(400, response.statusCode());
        assertTrue(json(response).has("error"));
    }

    // ================= POST /elevators/{id}/status και GET /elevators =================

    @Test
    public void statusReportReturnsOk() throws Exception {
        HttpResponse<String> response = post("/elevators/A/status", status("A", 0));

        assertEquals(200, response.statusCode());
        assertTrue(json(response).get("ok").asBoolean());
    }

    @Test
    public void statusWithWrongLetterReturns400() throws Exception {
        HttpResponse<String> response = post("/elevators/Z/status", status("Z", 0));

        assertEquals(400, response.statusCode());
        assertTrue(json(response).has("error"));
    }

    @Test
    public void statusWithBadJsonReturns400() throws Exception {
        HttpResponse<String> response = post("/elevators/A/status", "this is not json");

        assertEquals(400, response.statusCode());
    }

    @Test
    public void statusWithoutLetterReturns405() throws Exception {
        assertEquals(405, post("/elevators/", status("A", 0)).statusCode());
    }

    @Test
    public void statusWithExtraPartsReturns405() throws Exception {
        assertEquals(405, post("/elevators/A/status/extra", status("A", 0)).statusCode());
        assertEquals(405, post("/elevators/A/hello", status("A", 0)).statusCode());
    }

    @Test
    public void reportedElevatorAppearsInList() throws Exception {
        post("/elevators/B/status", status("B", 10));

        HttpResponse<String> response = get("/elevators");
        JsonNode elevators = json(response).get("elevators");

        assertEquals(200, response.statusCode());
        assertEquals(1, elevators.size());
        assertEquals("B", elevators.get(0).get("id").asText());
        assertEquals(10, elevators.get(0).get("floor").asInt());
        assertTrue(elevators.get(0).get("alive").asBoolean());
    }

    // ================= POST /request =================

    @Test
    public void requestReturnsNearestElevator() throws Exception {
        post("/elevators/A/status", status("A", 0));
        post("/elevators/D/status", status("D", 25));

        HttpResponse<String> response = post("/request", "{\"from\":25,\"to\":3}");
        JsonNode body = json(response);

        assertEquals(200, response.statusCode());
        assertEquals(1, body.get("requestId").asInt());   // πρώτο αίτημα του καινούριου server
        assertEquals("D", body.get("elevator").asText());
        assertEquals(25, body.get("from").asInt());
        assertEquals(3, body.get("to").asInt());
    }

    @Test
    public void requestWithoutElevatorsReturns503() throws Exception {
        HttpResponse<String> response = post("/request", "{\"from\":2,\"to\":7}");

        assertEquals(503, response.statusCode());
        assertTrue(json(response).has("error"));
    }

    @Test
    public void requestWithFloorOutsideBuildingReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "{\"from\":0,\"to\":99}");

        assertEquals(400, response.statusCode());
    }

    @Test
    public void requestWithSameFloorsReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "{\"from\":5,\"to\":5}");

        assertEquals(400, response.statusCode());
    }

    @Test
    public void requestWithBadJsonReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "hello");

        assertEquals(400, response.statusCode());
    }

    // ================= Λάθος διεύθυνση ή μέθοδος =================

    @Test
    public void wrongMethodReturns405() throws Exception {
        HttpResponse<String> response = get("/request");

        assertEquals(405, response.statusCode());
    }

    @Test
    public void unknownAddressReturns405() throws Exception {
        HttpResponse<String> response = get("/abc");

        assertEquals(405, response.statusCode());
        assertTrue(json(response).has("error"));
    }
}
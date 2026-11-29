package gr.aueb.elevators.central.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.registry.ElevatorRegistry;
import gr.aueb.elevators.central.service.CentralService;

import com.sun.net.httpserver.HttpServer;


// Κλάση test για την CentralServer.
// Ξεκινάει τον πραγματικό server και του στέλνει πραγματικά μηνύματα HTTP.
public class CentralServerTest {

    // Η διεύθυνση του server
    private static final String BASE = "http://localhost:8000";

    // Ο "αποστολέας" μηνυμάτων HTTP (έτοιμος στη Java)
    private static HttpClient client = HttpClient.newHttpClient();

    // Τρέχει ΜΙΑ φορά, πριν από όλα τα τεστ: ξεκινάει τον server
    @BeforeAll
    public static void startServer() throws IOException {
        // Κτίριο με 5 ανελκυστήρες και 30 ορόφους (0 έως 29)
        CentralService service = new CentralService(new ElevatorRegistry(), Config.defaults(), new ElevatorClient());
        CentralServer server = new CentralServer(service);
        server.start();

        // Ένας ψεύτικος ανελκυστήρας στη θύρα 9004: δέχεται κάθε εντολή /command με 200
        HttpServer fakeElevator = HttpServer.create(new InetSocketAddress(9004), 0);
        fakeElevator.createContext("/command", exchange -> {
            byte[] ok = "{\"ok\":true}".getBytes();
            exchange.sendResponseHeaders(200, ok.length);
            exchange.getResponseBody().write(ok);
            exchange.close();
        });
        fakeElevator.start();
    }

    // Στέλνει GET και επιστρέφει την απάντηση
    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Στέλνει POST με κείμενο JSON και επιστρέφει την απάντηση
    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Στέλνει PUT με κείμενο JSON και επιστρέφει την απάντηση
    private HttpResponse<String> put(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + path))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // Φτιάχνει το JSON της κατάστασης ενός ανελκυστήρα
    // Όλοι έχουν τη διεύθυνση του ψεύτικου ανελκυστήρα (θύρα 9004), που λέει πάντα "OK".
    private String status(String id, int floor) {
        return "{\"id\":\"" + id + "\",\"url\":\"http://localhost:9004\",\"floor\":" + floor
                + ",\"direction\":\"IDLE\",\"state\":\"IDLE\",\"load\":0,\"capacity\":8}";
    }

    // ================= GET /config και PUT /config =================

    // Τεστ 1: GET /config δίνει 200 και τις αρχικές ρυθμίσεις, σε JSON
    @Test
    public void getConfigReturnsSettings() throws Exception {
        HttpResponse<String> response = get("/config");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"floors\":30"));
        assertTrue(response.body().contains("\"strategy\":\"nearest\""));
        // Η απάντηση λέει ότι είναι JSON
        assertTrue(response.headers().firstValue("Content-Type").get().contains("application/json"));
    }

    // Τεστ 2: PUT /config αλλάζει τις ρυθμίσεις
    @Test
    public void putConfigChangesSettings() throws Exception {
        HttpResponse<String> response = put("/config",
                "{\"elevators\":6,\"floors\":40,\"strategy\":\"nearest\"}");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"floors\":40"));

        // Το GET δείχνει πλέον τις νέες ρυθμίσεις
        assertTrue(get("/config").body().contains("\"floors\":40"));

        // Γυρίζουμε τις αρχικές ρυθμίσεις, για να μην επηρεαστούν τα άλλα τεστ
        put("/config", "{\"elevators\":5,\"floors\":30,\"strategy\":\"nearest\"}");
    }

    // Τεστ 3: PUT /config με τιμές εκτός ορίων δίνει 400
    @Test
    public void putConfigWithWrongValuesReturns400() throws Exception {
        HttpResponse<String> response = put("/config",
                "{\"elevators\":5,\"floors\":500,\"strategy\":\"nearest\"}");

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("\"error\""));
    }

    // ================= POST /elevators/{id}/status και GET /elevators =================

    // Τεστ 4: ένας ανελκυστήρας στέλνει κατάσταση και παίρνει {"ok":true}
    @Test
    public void statusReportReturnsOk() throws Exception {
        HttpResponse<String> response = post("/elevators/A/status", status("A", 0));

        assertEquals(200, response.statusCode());
        assertEquals("{\"ok\":true}", response.body());
    }

    // Τεστ 5: λάθος γράμμα ανελκυστήρα δίνει 400
    @Test
    public void statusWithWrongLetterReturns400() throws Exception {
        HttpResponse<String> response = post("/elevators/Z/status", status("Z", 0));

        assertEquals(400, response.statusCode());
    }

    // Τεστ 6: χαλασμένο JSON στην κατάσταση δίνει 400
    @Test
    public void statusWithBadJsonReturns400() throws Exception {
        HttpResponse<String> response = post("/elevators/A/status", "this is not json");

        assertEquals(400, response.statusCode());
    }

    // Τεστ 7: μετά από μια αναφορά, ο ανελκυστήρας φαίνεται στο GET /elevators
    @Test
    public void reportedElevatorAppearsInList() throws Exception {
        post("/elevators/B/status", status("B", 10));

        HttpResponse<String> response = get("/elevators");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("{\"elevators\":["));
        assertTrue(response.body().contains("\"id\":\"B\""));
    }

    // ================= POST /request =================

    // Τεστ 8: σωστό αίτημα παίρνει requestId και τον πιο κοντινό ανελκυστήρα
    @Test
    public void requestReturnsNearestElevator() throws Exception {
        // Ο D είναι στον όροφο 25, κανένας άλλος δεν είναι εκεί κοντά
        post("/elevators/D/status", status("D", 25));

        HttpResponse<String> response = post("/request", "{\"from\":25,\"to\":3}");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"requestId\":"));
        assertTrue(response.body().contains("\"elevator\":\"D\""));
        assertTrue(response.body().contains("\"from\":25"));
        assertTrue(response.body().contains("\"to\":3"));
    }

    // Τεστ 9: όροφος εκτός κτιρίου δίνει 400
    @Test
    public void requestWithFloorOutsideBuildingReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "{\"from\":0,\"to\":99}");

        assertEquals(400, response.statusCode());
    }

    // Τεστ 10: ίδιος όροφος αφετηρίας και προορισμού δίνει 400
    @Test
    public void requestWithSameFloorsReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "{\"from\":5,\"to\":5}");

        assertEquals(400, response.statusCode());
    }

    // Τεστ 11: χαλασμένο JSON στο αίτημα δίνει 400
    @Test
    public void requestWithBadJsonReturns400() throws Exception {
        HttpResponse<String> response = post("/request", "hello");

        assertEquals(400, response.statusCode());
    }

    // ================= Λάθος διεύθυνση ή μέθοδος =================

    // Τεστ 12: λάθος μέθοδος (GET αντί για POST) δίνει 405
    @Test
    public void wrongMethodReturns405() throws Exception {
        HttpResponse<String> response = get("/request");

        assertEquals(405, response.statusCode());
    }

    // Τεστ 13: διεύθυνση που δεν υπάρχει δίνει 405
    @Test
    public void unknownAddressReturns405() throws Exception {
        HttpResponse<String> response = get("/abc");

        assertEquals(405, response.statusCode());
    }
}

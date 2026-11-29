package gr.aueb.elevators.elevator.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.devices.Display;
import gr.aueb.elevators.elevator.devices.Doors;
import gr.aueb.elevators.elevator.devices.Motor;
import gr.aueb.elevators.elevator.logic.Elevator;
import gr.aueb.elevators.elevator.logic.StopScheduler;
import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.testutil.FakeServer;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// These tests start the real REST server on a free port and send real HTTP requests to it.
// The elevator thread is not started, so the commands are only accepted and stay in the queue.
class ElevatorApiServerTest {

    private CabinConfig config;
    private Elevator elevator;
    private ElevatorApiServer server;
    private int port;
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    // The answer of the server: the code (200, 400...) and the JSON text.
    private record Reply(int code, String body) { }

    @BeforeEach
    void setUp() throws IOException {
        config = new CabinConfig();
        elevator = new Elevator("A", "http://localhost:9001", config, new StopScheduler(),
                new Motor(), new Doors(), new Display(), new EvaluationClient("http://localhost:1"));
        port = FakeServer.freePort();
        server = new ElevatorApiServer(elevator, config, port);
        server.start();
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    private Reply call(String method, String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return new Reply(response.statusCode(), response.body());
    }

    // ---------- POST /command ----------

    @Test
    void commandWithCorrectDataIsAccepted() throws Exception {
        Reply reply = call("POST", "/command", "{\"requestId\":1,\"from\":0,\"to\":5}");

        assertEquals(200, reply.code());
        assertEquals("{\"ok\":true}", reply.body());
        assertEquals(1, elevator.getStatus().getActiveRequests());
    }

    @Test
    void commandWithAFloorThatDoesNotExistGets400() throws Exception {
        Reply reply = call("POST", "/command", "{\"requestId\":1,\"from\":0,\"to\":99}");

        assertEquals(400, reply.code());
        assertTrue(reply.body().contains("\"error\""));
        assertEquals(0, elevator.getStatus().getActiveRequests());
    }

    @Test
    void commandWithMissingFieldsGets400() throws Exception {
        Reply reply = call("POST", "/command", "{\"requestId\":1,\"from\":0}");

        assertEquals(400, reply.code());
        assertTrue(reply.body().contains("required"));
    }

    @Test
    void commandWithAnEmptyBodyGets400() throws Exception {
        Reply reply = call("POST", "/command", "");

        assertEquals(400, reply.code());
    }

    @Test
    void commandWithTheSameRequestIdTwiceGets400() throws Exception {
        call("POST", "/command", "{\"requestId\":1,\"from\":0,\"to\":5}");

        Reply reply = call("POST", "/command", "{\"requestId\":1,\"from\":2,\"to\":6}");

        assertEquals(400, reply.code());
    }

    @Test
    void commandWhenTheElevatorIsFullGets409() throws Exception {
        config.update(null, null, 1, null);   // capacity 1
        call("POST", "/command", "{\"requestId\":1,\"from\":0,\"to\":5}");

        Reply reply = call("POST", "/command", "{\"requestId\":2,\"from\":0,\"to\":6}");

        assertEquals(409, reply.code());
        assertEquals("{\"error\":\"Elevator is full\"}", reply.body());
    }

    @Test
    void commandWithTheWrongMethodGets405() throws Exception {
        Reply reply = call("GET", "/command", null);

        assertEquals(405, reply.code());
        assertTrue(reply.body().contains("\"error\""));
    }

    // ---------- GET /status ----------

    @Test
    void statusShowsTheStateOfTheElevator() throws Exception {
        Reply reply = call("GET", "/status", null);

        assertEquals(200, reply.code());
        assertTrue(reply.body().contains("\"id\":\"A\""));
        assertTrue(reply.body().contains("\"floor\":0"));
        assertTrue(reply.body().contains("\"direction\":\"IDLE\""));
        assertTrue(reply.body().contains("\"state\":\"IDLE\""));
        assertTrue(reply.body().contains("\"capacity\":8"));
        assertTrue(reply.body().contains("\"nextStop\":-1"));
    }

    @Test
    void statusShowsTheCommandsThatWereAccepted() throws Exception {
        call("POST", "/command", "{\"requestId\":1,\"from\":3,\"to\":5}");

        Reply reply = call("GET", "/status", null);

        assertTrue(reply.body().contains("\"activeRequests\":1"));
        assertTrue(reply.body().contains("\"nextStop\":3"));
    }

    @Test
    void statusWithTheWrongMethodGets405() throws Exception {
        Reply reply = call("POST", "/status", "{}");

        assertEquals(405, reply.code());
    }

    // ---------- /config ----------

    @Test
    void getConfigShowsTheSettings() throws Exception {
        Reply reply = call("GET", "/config", null);

        assertEquals(200, reply.code());
        assertEquals("{\"floorTimeMs\":1000,\"doorTimeMs\":500,\"capacity\":8,\"floors\":30}", reply.body());
    }

    @Test
    void putConfigChangesOnlyTheValuesThatAreSent() throws Exception {
        Reply reply = call("PUT", "/config", "{\"floorTimeMs\":200,\"capacity\":4}");

        assertEquals(200, reply.code());
        assertEquals(200, config.getFloorTimeMs());
        assertEquals(4, config.getCapacity());
        assertEquals(500, config.getDoorTimeMs());   // it was not sent, so it did not change
        assertTrue(reply.body().contains("\"floorTimeMs\":200"));
    }

    @Test
    void putConfigWithAWrongValueGets400AndChangesNothing() throws Exception {
        Reply reply = call("PUT", "/config", "{\"floorTimeMs\":200,\"capacity\":0}");

        assertEquals(400, reply.code());
        assertEquals(1000, config.getFloorTimeMs());
        assertEquals(8, config.getCapacity());
    }

    @Test
    void configWithTheWrongMethodGets405() throws Exception {
        Reply reply = call("DELETE", "/config", null);

        assertEquals(405, reply.code());
    }

    // ---------- The server itself ----------

    @Test
    void theAnswersAreJson() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/status")).GET().build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

        String type = response.headers().firstValue("Content-Type").orElse("");
        assertTrue(type.startsWith("application/json"));
    }

    @Test
    void startFailsWhenThePortIsAlreadyUsed() {
        // The port is already used by the server of this test.
        ElevatorApiServer second = new ElevatorApiServer(elevator, config, port);

        boolean failed = false;
        try {
            second.start();
        } catch (IOException e) {
            failed = true;
        }
        second.stop();

        assertTrue(failed);
    }
}


package gr.aueb.elevators.elevator.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.testutil.FakeServer;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EvaluationClientTest {

    private FakeServer server;   // plays the role of the evaluation system

    @BeforeEach
    void setUp() throws IOException {
        server = new FakeServer(200);
    }

    @AfterEach
    void tearDown() {
        server.stop();
    }

    @Test
    void sendsThePostRequestToTheEventsAddress() {
        EvaluationClient client = new EvaluationClient(server.getUrl());

        client.sendEvent(7, "B", "PICKED_UP", 4);

        assertTrue(server.waitForRequests(1, 3000));
        assertEquals("/events", server.getPaths().get(0));
        assertEquals("POST", server.getMethods().get(0));
    }

    @Test
    void theBodyHasAllTheFieldsOfTheEvent() {
        EvaluationClient client = new EvaluationClient(server.getUrl());

        client.sendEvent(7, "B", "DROPPED_OFF", 4);

        assertTrue(server.waitForRequests(1, 3000));
        String body = server.getBodies().get(0);
        assertTrue(body.contains("\"requestId\":7"));
        assertTrue(body.contains("\"elevator\":\"B\""));
        assertTrue(body.contains("\"type\":\"DROPPED_OFF\""));
        assertTrue(body.contains("\"floor\":4"));
        assertTrue(body.contains("\"time\":"));
    }

    @Test
    void theTimeIsTheCurrentTimeInMilliseconds() {
        EvaluationClient client = new EvaluationClient(server.getUrl());
        long before = System.currentTimeMillis();

        client.sendEvent(1, "A", "PICKED_UP", 0);

        assertTrue(server.waitForRequests(1, 3000));
        long after = System.currentTimeMillis();
        String body = server.getBodies().get(0);
        String number = body.substring(body.indexOf("\"time\":") + 7, body.indexOf('}'));
        long time = Long.parseLong(number);
        assertTrue(time >= before && time <= after);
    }

    @Test
    void doesNotThrowWhenTheEvaluationSystemIsNotRunning() throws IOException {
        int closedPort = FakeServer.freePort();   // nobody listens on this port
        EvaluationClient client = new EvaluationClient("http://localhost:" + closedPort);

        client.sendEvent(1, "A", "PICKED_UP", 0);   // it must simply continue without an error
    }

    @Test
    void doesNotThrowWhenTheAddressIsWrong() {
        EvaluationClient client = new EvaluationClient("this is not an address");

        client.sendEvent(1, "A", "PICKED_UP", 0);
    }
}


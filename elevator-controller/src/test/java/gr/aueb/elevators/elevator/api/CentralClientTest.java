package gr.aueb.elevators.elevator.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.devices.Display;
import gr.aueb.elevators.elevator.devices.Doors;
import gr.aueb.elevators.elevator.devices.Motor;
import gr.aueb.elevators.elevator.logic.Elevator;
import gr.aueb.elevators.elevator.logic.StopScheduler;
import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.model.CabinState;
import gr.aueb.elevators.elevator.model.CabinStatus;
import gr.aueb.elevators.elevator.model.MoveDirection;
import gr.aueb.elevators.elevator.testutil.FakeServer;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CentralClientTest {

    private FakeServer server;   // plays the role of the central controller

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    private CabinStatus status() {
        return new CabinStatus("C", "http://localhost:9003", 3, MoveDirection.UP,
                CabinState.MOVING, 1, 8, 2, 7);
    }

    private Elevator newElevator() {
        return new Elevator("C", "http://localhost:9003", new CabinConfig(), new StopScheduler(),
                new Motor(), new Doors(), new Display(), new EvaluationClient("http://localhost:1"));
    }

    @Test
    void sendStatusReturnsTrueWhenTheCentralAnswers200() throws IOException {
        server = new FakeServer(200);
        CentralClient client = new CentralClient(server.getUrl());

        assertTrue(client.sendStatus(status()));
    }

    @Test
    void sendStatusPostsToTheAddressOfThisElevator() throws IOException {
        server = new FakeServer(200);
        CentralClient client = new CentralClient(server.getUrl());

        client.sendStatus(status());

        assertEquals("/elevators/C/status", server.getPaths().get(0));
        assertEquals("POST", server.getMethods().get(0));
    }

    @Test
    void sendStatusSendsTheStatusAsJson() throws IOException {
        server = new FakeServer(200);
        CentralClient client = new CentralClient(server.getUrl());

        client.sendStatus(status());

        assertEquals(JsonUtil.statusToJson(status()), server.getBodies().get(0));
    }

    @Test
    void sendStatusReturnsFalseWhenTheCentralAnswersWithAnError() throws IOException {
        server = new FakeServer(500);
        CentralClient client = new CentralClient(server.getUrl());

        assertFalse(client.sendStatus(status()));
    }

    @Test
    void sendStatusReturnsFalseWhenTheCentralIsNotRunning() throws IOException {
        int closedPort = FakeServer.freePort();   // nobody listens on this port
        CentralClient client = new CentralClient("http://localhost:" + closedPort);

        assertFalse(client.sendStatus(status()));
    }

    @Test
    void startReportingSendsTheStatusAgainAndAgain() throws IOException {
        server = new FakeServer(200);
        CentralClient client = new CentralClient(server.getUrl());

        client.startReporting(newElevator(), 50);

        assertTrue(server.waitForRequests(3, 5000), "it should send at least 3 reports");
        assertEquals("/elevators/C/status", server.getPaths().get(0));
    }

    @Test
    void startReportingKeepsTryingWhenTheCentralIsNotRunningYet() throws IOException {
        // First the central is not running. The reporter must not stop because of the errors.
        int port = FakeServer.freePort();
        CentralClient client = new CentralClient("http://localhost:" + port);
        client.startReporting(newElevator(), 50);

        // Now the central starts on the same port, and the reports must reach it.
        server = new FakeServer(200, port);

        assertTrue(server.waitForRequests(1, 5000));
    }
}

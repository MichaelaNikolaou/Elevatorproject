package gr.aueb.elevators.central.client;

import com.sun.net.httpserver.HttpServer;
import gr.aueb.elevators.central.model.ElevatorStatus;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ElevatorClientTest {

    // Starts a fake elevator on a free port. It answers with the given
    // status code and stores the body of the message it receives.
    private HttpServer startFakeElevator(int answer, AtomicReference<String> received)
            throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/command", exchange -> {
            byte[] bytes = exchange.getRequestBody().readAllBytes();
            received.set(new String(bytes, StandardCharsets.UTF_8));
            exchange.sendResponseHeaders(answer, -1);
            exchange.close();
        });
        server.start();
        return server;
    }

    // Makes an elevator status that points to the fake elevator
    private ElevatorStatus elevatorAt(HttpServer server) {
        int port = server.getAddress().getPort();
        return new ElevatorStatus("A", "http://localhost:" + port, 0, 8);
    }

    @Test
    void returnsTrueWhenElevatorAnswers200() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer server = startFakeElevator(200, received);

        try {
            ElevatorClient client = new ElevatorClient();

            // Answer 200 = the command was accepted
            assertTrue(client.send(elevatorAt(server), 1, 0, 5));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void returnsFalseWhenElevatorAnswers500() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer server = startFakeElevator(500, received);

        try {
            ElevatorClient client = new ElevatorClient();

            // Any answer other than 200 = the command was not accepted
            assertFalse(client.send(elevatorAt(server), 1, 0, 5));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void returnsFalseWhenElevatorDoesNotAnswer() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer server = startFakeElevator(200, received);
        ElevatorStatus elevator = elevatorAt(server);

        // Stop the fake elevator, so nobody is listening any more
        server.stop(0);

        ElevatorClient client = new ElevatorClient();

        // The client must not crash, it just reports false
        assertFalse(client.send(elevator, 1, 0, 5));
    }

    @Test
    void sendsTheCorrectJson() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer server = startFakeElevator(200, received);

        try {
            ElevatorClient client = new ElevatorClient();
            client.send(elevatorAt(server), 7, 2, 9);

            // The message must have the field names of the team interface
            assertEquals("{\"requestId\":7,\"from\":2,\"to\":9}", received.get());
        } finally {
            server.stop(0);
        }
    }
}


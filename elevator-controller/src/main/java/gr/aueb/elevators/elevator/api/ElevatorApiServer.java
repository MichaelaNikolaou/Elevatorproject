package gr.aueb.elevators.elevator.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gr.aueb.elevators.elevator.logic.Elevator;
import gr.aueb.elevators.elevator.model.CabinConfig;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// The REST server of the elevator. It listens for:
//   POST /command   the central controller gives us a passenger
//   GET  /status    anyone asks for our status
//   PUT  /config    anyone changes our settings (GET /config shows them)
public class ElevatorApiServer {

    private final Elevator elevator;
    private final CabinConfig config;
    private final int port;
    private HttpServer server;

    public ElevatorApiServer(Elevator elevator, CabinConfig config, int port) {
        this.elevator = elevator;
        this.config = config;
        this.port = port;
    }

    // Starts listening. Throws IOException if the port is already used.
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/command", exchange -> handleCommand(exchange));
        server.createContext("/status", exchange -> handleStatus(exchange));
        server.createContext("/config", exchange -> handleConfig(exchange));
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // POST /command  body: {"requestId":1,"from":0,"to":5}
    private void handleCommand(HttpExchange exchange) throws IOException {
        try {
            if (!exchange.getRequestMethod().equals("POST")) {
                send(exchange, 405, JsonUtil.error("Method not allowed"));
                return;
            }

            String body = readBody(exchange);
            Integer requestId = JsonUtil.getInt(body, "requestId");
            Integer from = JsonUtil.getInt(body, "from");
            Integer to = JsonUtil.getInt(body, "to");

            if (requestId == null || from == null || to == null) {
                send(exchange, 400, JsonUtil.error("requestId, from and to are required"));
                return;
            }

            elevator.acceptCommand(requestId, from, to);
            send(exchange, 200, JsonUtil.ok());

        } catch (IllegalArgumentException e) {
            // Wrong data (e.g. a floor that does not exist).
            send(exchange, 400, JsonUtil.error(e.getMessage()));
        } catch (IllegalStateException e) {
            // The elevator can not take the passenger (e.g. it is full): the central tries another one.
            send(exchange, 409, JsonUtil.error(e.getMessage()));
        } catch (Exception e) {
            send(exchange, 500, JsonUtil.error("Internal error"));
        }
    }

    // GET /status
    private void handleStatus(HttpExchange exchange) throws IOException {
        try {
            if (!exchange.getRequestMethod().equals("GET")) {
                send(exchange, 405, JsonUtil.error("Method not allowed"));
                return;
            }
            send(exchange, 200, JsonUtil.statusToJson(elevator.getStatus()));
        } catch (Exception e) {
            send(exchange, 500, JsonUtil.error("Internal error"));
        }
    }

    // GET /config shows the settings, PUT /config changes the ones that are in the body
    private void handleConfig(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();

            if (method.equals("PUT")) {
                String body = readBody(exchange);
                config.update(
                        JsonUtil.getInt(body, "floorTimeMs"),
                        JsonUtil.getInt(body, "doorTimeMs"),
                        JsonUtil.getInt(body, "capacity"),
                        JsonUtil.getInt(body, "floors"));
                send(exchange, 200, JsonUtil.configToJson(config));

            } else if (method.equals("GET")) {
                send(exchange, 200, JsonUtil.configToJson(config));

            } else {
                send(exchange, 405, JsonUtil.error("Method not allowed"));
            }

        } catch (IllegalArgumentException e) {
            send(exchange, 400, JsonUtil.error(e.getMessage()));
        } catch (Exception e) {
            send(exchange, 500, JsonUtil.error("Internal error"));
        }
    }

    // Reads the body of the request as text.
    private String readBody(HttpExchange exchange) throws IOException {
        byte[] bytes = exchange.getRequestBody().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // Sends the answer: a code (200, 400...) and a JSON text.
    private void send(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream out = exchange.getResponseBody();
        out.write(bytes);
        out.close();
    }
}

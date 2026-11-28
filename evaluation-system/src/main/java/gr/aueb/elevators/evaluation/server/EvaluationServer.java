package gr.aueb.elevators.evaluation.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gr.aueb.elevators.evaluation.model.ElevatorEvent;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Ο REST server του συστήματος αξιολόγησης.
 * GET /status -> {"status":"ok"}
 * POST /events -> δέχεται ένα ElevatorEvent σε JSON
 */
public class EvaluationServer {

    private final int port;
    private final ObjectMapper mapper = new ObjectMapper();
    private HttpServer server;
    private int eventCount = 0; // πόσα γεγονότα έχουμε δεχτεί

    public EvaluationServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/status", this::handleStatus);
        server.createContext("/events", this::handleEvent);
        server.start();
        System.out.println("Evaluation System listening on port " + port);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    public int getEventCount() {
        return eventCount;
    }

    //---- endpoints ----

    private void handleStatus(HttpExchange exchange) throws IOException {
        send(exchange, 200, "{\"status\":\"ok\"}");
    } 

    private void handleEvent(HttpExchange exchange) throws IOException {
        // Δεχόμαστε μόνο POST
        if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error":\"Only POST is allowed\"}");
            return;
        }

        try {
            // Διαβάζουμε το σώμα του μηνύματος
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            //JSON -> Java με το Jackson
            ElevatorEvent event = mapper.readValue(body, ElevatorEvent.class);
            eventCount++;

            System.out.println("Γεγονός #" + eventCount + ": ανελκυστήρας" + event.elevator()
             + " " + event.type() + "στον όροφο" + event.floor());

             send(exchange, 200, "{\"received\":true}");
        } catch (Exception e) {
            // Λάθος JSON ή λάθος τιμές
            send(exchange, 400, "{\"error\":\"Invalid event\"}");
        }
    }

    // ---- βοηθητική μέθοδος ----

    private void send(HttpExchange exchange, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
    
    
}
    
    

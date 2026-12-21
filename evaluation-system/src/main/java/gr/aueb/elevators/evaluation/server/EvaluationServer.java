package gr.aueb.elevators.evaluation.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gr.aueb.elevators.evaluation.model.ElevatorEvent;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Ο REST server του συστήματος αξιολόγησης.
 * GET /status -> {"status":"ok"}
 * POST /events -> δέχεται ένα ElevatorEvent σε JSON
 */
public class EvaluationServer {

    private final int port;
    private final ObjectMapper mapper = new ObjectMapper();
    private HttpServer server;
    private final AtomicInteger eventCount = new AtomicInteger(0);

    public EvaluationServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/status", this::handleStatus);
        server.createContext("/events", this::handleEvent);
        server.start();
        System.out.println("Evaluation System listening on port " + getPort());
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // Η πραγματική θύρα(χρήσιμη όταν ο server ξεκινά με port 0)
    public int getPort() {
        return server != null ? server.getAddress().getPort() : port;
    }

    public int getEventCount() {
        return eventCount.get();
    }

    //---- endpoints ----

    private void handleStatus(HttpExchange exchange) throws IOException {
        send(exchange, 200, "{\"status\":\"ok\"}");
    } 

    private void handleEvent(HttpExchange exchange) throws IOException {
        // Δεχόμαστε μόνο POST
        if (!"POST".equals(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error\":\"Only POST is allowed\"}");
            return;
        }

        try (InputStream in = exchange.getRequestBody()) {
            // Διαβάζουμε το σώμα του μηνύματος
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            //JSON -> Java με το Jackson
            ElevatorEvent event = mapper.readValue(body, ElevatorEvent.class);
            int count = eventCount.incrementAndGet();

            System.out.println("Γεγονός #" + eventCount + ": ανελκυστήρας " + event.elevator()
             + " " + event.type() + " στον όροφο " + event.floor());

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
    
    

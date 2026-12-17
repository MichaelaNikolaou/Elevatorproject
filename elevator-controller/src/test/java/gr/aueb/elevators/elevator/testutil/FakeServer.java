package gr.aueb.elevators.elevator.testutil;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// A fake server for the tests. It plays the role of the central controller or of the
// evaluation system: it answers every request with a fixed code and remembers what it received.
public class FakeServer {

    private final HttpServer server;
    private final List<String> bodies = new CopyOnWriteArrayList<>();
    private final List<String> paths = new CopyOnWriteArrayList<>();
    private final List<String> methods = new CopyOnWriteArrayList<>();

    // Starts a server on a free port that answers every request with the given code.
    public FakeServer(int responseCode) throws IOException {
        this(responseCode, 0);
    }

    // Starts a server on the given port (0 means: any free port).
    public FakeServer(int responseCode, int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", exchange -> {
            byte[] request = exchange.getRequestBody().readAllBytes();
            bodies.add(new String(request, StandardCharsets.UTF_8));
            paths.add(exchange.getRequestURI().getPath());
            methods.add(exchange.getRequestMethod());

            byte[] answer = "{\"ok\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseCode, answer.length);
            exchange.getResponseBody().write(answer);
            exchange.close();
        });
        server.start();
    }

    // Finds a port that nobody is using right now.
    public static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    public String getUrl() {
        return "http://localhost:" + server.getAddress().getPort();
    }

    public List<String> getBodies() {
        return bodies;
    }

    public List<String> getPaths() {
        return paths;
    }

    public List<String> getMethods() {
        return methods;
    }

    public int requestCount() {
        return bodies.size();
    }

    // Waits until the server has received at least n requests (or the time is over).
    public boolean waitForRequests(int n, long timeoutMs) {
        return Wait.until(() -> bodies.size() >= n, timeoutMs);
    }

    public void stop() {
        server.stop(0);
    }
}


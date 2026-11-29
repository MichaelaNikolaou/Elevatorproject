package gr.aueb.elevators.central.http;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.service.CentralService;

//λαμβλάνει τα μηνύματα τα οποια στέλνει στην CentralService και αυτό που λαμβάνει
//το μετατρέπει σε μηνύματα τύπου Json
public class CentralServer implements HttpHandler {

    private CentralService service;
    private Json json = new Json();

    public CentralServer(CentralService service) {
        this.service = service;
    }

    //ξεκινάει ο server στη θύρα 8000
    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/", this);   // όλα τα μηνύματα πάνε στη handle
        server.start();
        System.out.println("Central controller started on port 8000");
    }

    //καλείται για κάθε μήνυμα που φτάνει και ελέγχει το είδος του μηνύματος 
    //σε περίπτωση οποιυδήποτε λάθους πετάει την αντίστοιχη εξαίρεση
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();      // GET, POST ή PUT
        String path = exchange.getRequestURI().getPath(); // π.χ. "/request"

        try {
            if (path.equals("/request") && method.equals("POST")) {
                newRequest(exchange);
            } else if (path.equals("/config") && method.equals("GET")) {
                getConfig(exchange);
            } else if (path.equals("/config") && method.equals("PUT")) {
                changeConfig(exchange);
            } else if (path.equals("/elevators") && method.equals("GET")) {
                getElevators(exchange);
            } else if (path.startsWith("/elevators/") && method.equals("POST")) {
                elevatorStatus(exchange, path);
            } else {
                send(exchange, 405, "{\"error\":\"wrong address or method\"}");
            }
        } catch (IllegalArgumentException e) {
            // λάθος δεδομένα
            send(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (IllegalStateException e) {
            // κανένας ανελκυστήρας διαθέσιμος
            send(exchange, 503, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            // κάτι άλλο πήγε στραβά
            send(exchange, 500, "{\"error\":\"internal error\"}");
        }
    }

     // επιβάτης ζητάει ανελκυστήρα
     // POST /request
     private void newRequest(HttpExchange exchange) throws IOException {
        TripRequest trip = json.parseTripRequest(readBody(exchange));
        int requestId = service.submitRequest(trip);
        String elevator = service.assignElevator(trip, requestId);

        String answer = "{\"requestId\":" + requestId
                + ",\"elevator\":\"" + elevator + "\""
                + ",\"from\":" + trip.from()
                + ",\"to\":" + trip.to() + "}";
        send(exchange, 200, answer);
    }

    //δίνει τις ρυθμίσεις ενός ανελκυστήρα
    // GET /config
    private void getConfig(HttpExchange exchange) throws IOException {
        send(exchange, 200, json.configToJson(service.getConfig()));
    }

    //αλλάζει τις ρυθμίσεις ενός ανελκυστήρα
    // PUT /config
    private void changeConfig(HttpExchange exchange) throws IOException {
        Config config = json.parseConfigUpdate(readBody(exchange), service.getConfig());
        service.setConfig(config);
        send(exchange, 200, json.configToJson(config));
    }

    //επιστρέφει την κατάσταση όλων των ανελκυστήρων μαζί 
    // GET /elevators
    private void getElevators(HttpExchange exchange) throws IOException {
              ElevatorStatus[] elevators = service.getElevators();

        // Tell for each elevator if it is working.
        boolean[] alive = new boolean[elevators.length];
        for (int i = 0; i < elevators.length; i++) {
            alive[i] = service.isAlive(elevators[i].getId());
        }

        send(exchange, 200, json.elevatorsToJson(elevators, alive));
    }

    //ένας ανελκυστήρας στέλνει την κατάστασή του
    // POST /elevators/{id}/status
    private void elevatorStatus(HttpExchange exchange, String path) throws IOException {
        
        String id = path.split("/")[2];

        ElevatorStatus status = json.parseStatus(readBody(exchange));
        status.setId(id);
        service.reportStatus(status);
        send(exchange, 200, "{\"ok\":true}");
    }

    //διαβάζει το κείμενο με το οποίο ήρθε το μήνυμα
    private String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), "UTF-8");
    }

    //στέλει απάντηση κωδικό και μήνυμα Json
    private void send(HttpExchange exchange, int code, String text) throws IOException {
        byte[] bytes = text.getBytes("UTF-8");         //το κείμενο μετατρέπεται σε bytes
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, bytes.length);
        OutputStream out = exchange.getResponseBody();
        out.write(bytes);                   //γράφει τα bytes που χρησιμοποιήθηκαν 
        out.close();                        //κλείνει τον αγωγό 
    }
}

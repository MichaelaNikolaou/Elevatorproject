package gr.aueb.elevators.evaluation.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;


import static org.junit.jupiter.api.Assertions.*;

class EvaluationServerTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private EvaluationServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach 
    void setUp() throws IOException {
        //θύρα 0: ο server διαλέγει μόωος του ελεύθερη θύρα
        server = new EvaluationServer(0);
        server.start();
        client = HttpClient.newHttpClient();
        baseUrl = "http://localhost:" + server.getPort();
    }

    @AfterEach 
    void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    // ---- βοηθητικές μέθοδοι ----

    // Φτιάχνει το JSON ενός ElevatorEvent με τον serializer του Jackson
    private static String eventJson(String elevator, String type, int floor)
            throws JsonProcessingException {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("elevator", elevator);
        fields.put("type", type);
        fields.put("floor", floor);
        fields.put("timestamp", 1000);
        return MAPPER.writeValueAsString(fields);
    }


    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
    
    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
        .POST(HttpRequest.BodyPublishers.ofString(body))
        .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    // ---- GET /status ----

    /**  Το /status απαντά 200 με {"status" : "ok"}. */
    @Test 
    void statusReturnsOk() throws Exception {
        HttpResponse<String> response = get("/status");

        assertEquals(200, response.statusCode());
        assertEquals("{\"status\":\"ok\"}", response.body());
    }

    /** Η απάντηση είναι JSON. */
    @Test
    void statusReturnsJsonContentType() throws Exception {
        HttpResponse<String> response = get("/status");

        assertEquals("application/json",
         response.headers().firstValue("Content-Type").orElse(""));
    }

    @Test
    void portIsAssignedAfterStart() {
        assertTrue(server.getPort() > 0);
    }

    // ---- POST /events: έγκυρα γεγονότα ----

    /** Αρχικά ο server δεν έχει δεχτεί κανένα γεγονός. */
    @Test 
    void eventCountIsZeroInitially() {
        assertEquals(0, server.getEventCount());
    }

    /** Έγκυρο γεγονός: 200, {"received": thrue} και αύξηση του μετρητή. */
    @Test 
    void validEventAccepted() throws Exception {
        HttpResponse<String> response = post("/events", eventJson("A", "ARRIVED", 3));

        assertEquals(200, response.statusCode());
        assertEquals("{\"received\":true}", response.body());
        assertEquals(1, server.getEventCount());
    }

    /** Δεκτοί είναι όλοι οι τύποι γεγονότων του EventType. */
    @Test 
    void allEventTypesAreAccepted() throws Exception {
        String[] types = {"ARRIVED", "DOORS_OPEN", "DOORS_CLOSED"};

        for (String type : types) {
            HttpResponse<String> response = post("/events", eventJson("A", type, 1));

            assertEquals(200, response.statusCode());
            assertEquals("{\"received\":true}", response.body());
        }

        assertEquals(3, server.getEventCount());
    }

    /** Το ισόγειο (όροφος 0) είναι έγκυρος. */
    @Test 
    void floorZeroIsAccepted() throws Exception {
        HttpResponse<String> response = post("/events", eventJson("A", "ARRIVED", 0));

        assertEquals(200, response.statusCode());
        assertEquals(1, server.getEventCount());
    }

    /** Πολλά γεγονότα μετριούνται σωστά */
    @Test 
    void multipleEventsAreCounted() throws Exception {
        post("/events", eventJson("A", "ARRIVED", 1));
        post("/events", eventJson("B", "DOORS_OPEN", 2));
        post("/events", eventJson("A", "DOORS_CLOSED", 1));

        assertEquals(3, server.getEventCount());
    }

    // ---- POST /events: άκυρα γεγονότα ----

    /** μη έγκυρο JSON: 400 και ο μετρητής δεν αλλάζει */
    @Test 
    void malformedJsonReturns400() throws Exception {
        HttpResponse<String> response = post("/events", "this is not json");

        assertEquals(400, response.statusCode());
        assertEquals("{\"error\":\"Invalid event\"}", response.body());
        assertEquals(0, server.getEventCount());
    }

    /** Κενό σώμα: 400 */
    @Test 
    void emptyBodyReturns400() throws Exception {
        HttpResponse<String> response = post("/events", "");

        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Άγνωστος τύπος γεγονότος: 400. */
    @Test 
    void unknownEventTypeReturns400() throws Exception {
        HttpResponse<String> response = post("/events", eventJson("A", "NOT_A_REAL_TYPE", 3));

        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Κενό γράμμα ανελκυστήρα (απορρίπτεται από τον ElevatorEvent): 400 */
    @Test 
    void blankElevatorReturns400() throws Exception {
        HttpResponse<String> response = post("/events", eventJson("  ", "ARRIVED", 3));

        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Αρνητικός όροφος (απορρίπτεται από τον ElevatorEvent): 400 */
    @Test 
    void negativeFloorReturn400() throws Exception {
        HttpResponse<String> response = post("/events", eventJson("A", "ARRIVED", -1));
        
        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Λείπει ο τύπος γεγονότος (type == null): 400 */
    @Test 
    void missingTypeReturns400() throws Exception {
        HttpResponse<String> response = 
        post("/events", "{\"elevator\":\"A\",\"floor\":3,\"timestamp\":1000}");

        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Λείπει το γράμμα ανελκυστήρα(elevator == null): 400 */
    @Test 
    void missingElevatorReturns400() throws Exception {
        HttpResponse<String> response =  
        post("/events", "{\"type\":\"ARRIVED\",\"floor\":3,\"timestamp\":1000}");

        assertEquals(400, response.statusCode());
        assertEquals(0, server.getEventCount());
    }

    /** Ένα άκυρο γεγονός δεν επηρεάζει το μέτρημα των έγκυρων. */
    @Test 
    void invalidEventDoesNotAffectCountOfValidOnes() throws Exception {
        post("/events", eventJson("A", "ARRIVED", 1));
        post("/events", "this is not json");
        post("/events", eventJson("A", "DOORS_OPEN", 1));

        assertEquals(2, server.getEventCount());
    }

    // ---- μέθοδοι HTTP ----

    /** Το /events δέχεται μόνο POST, το GET δίνει 405. */
    @Test 
    void getOnEventsReturns405() throws Exception {
        HttpResponse<String> response = get("/events");

        assertEquals(405, response.statusCode());
        assertEquals("{\"error\":\"Only POST is allowed\"}", response.body());
        assertEquals(0, server.getEventCount());
    }

    // ---- stop ----

    /** Μετά το stop() ο server δεν απαντά πια. */
    @Test 
    void serverStopsAcceptingRequestsAfterStop() {
        server.stop();

        assertThrows(IOException.class, () -> get("/status"));
    }

    /** Το stop() πριν το start() δεν πρέπει να πετάει exception. */
    @Test 
    void stopBeforeStartDoesNotThrow() {
        EvaluationServer notStarted = new EvaluationServer(0);

        assertDoesNotThrow(notStarted::stop);
    }
       
}

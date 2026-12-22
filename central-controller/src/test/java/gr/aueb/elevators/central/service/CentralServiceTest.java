package gr.aueb.elevators.central.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.registry.ElevatorRegistry;

// Κλάση test για την CentralService
public class CentralServiceTest {

    private static final int ELEVATORS = 4;
    private static final int FLOORS = 10;                 // floors 0 to 9
    private static final int CAPACITY = 8;
    private static final String STRATEGY = "nearest";
    private static final String URL = "http://localhost";
    
// Fake ElevatorClient: sends nothing over the network.
    // It answers "OK" to every elevator except the letters in refuse,
    // and keeps in attempts every elevator it was asked to send to, in order.
    private static class FakeClient extends ElevatorClient {
        String refuse = "";      // e.g. "AB" means A and B refuse
        String attempts = "";    // e.g. "AB" means it tried A first, then B
        int lastRequestId = 0;

        @Override
        public boolean send(ElevatorStatus elevator, int requestId, int from, int to) {
            attempts = attempts + elevator.getId();
            lastRequestId = requestId;
            return !refuse.contains(elevator.getId());
        }
    }

    private Config config;
    private ElevatorRegistry registry;
    private FakeClient client;
    private CentralService service;

    // Runs before EACH test, so every test starts with new, empty objects
    @BeforeEach
    public void setUp() {
        config = new Config(ELEVATORS, FLOORS, STRATEGY);
        registry = new ElevatorRegistry();
        client = new FakeClient();
        service = new CentralService(registry, config, client);
    }

    // An empty elevator on the given floor
    private ElevatorStatus elevator(String id, int floor) {
        return elevatorWithLoad(id, floor, 0);
    }

    // An elevator on the given floor with the given number of people inside
    private ElevatorStatus elevatorWithLoad(String id, int floor, int load) {
        ElevatorStatus e = new ElevatorStatus(id, URL, floor, CAPACITY);
        e.setLoad(load);
        return e;
    }

    // ================= submitRequest =================

    @Test
    public void requestIdsStartFromOneAndIncrease() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));
        assertEquals(2, service.submitRequest(new TripRequest(3, 1)));
        assertEquals(3, service.submitRequest(new TripRequest(9, 0)));
    }

    @Test
    public void submitRequestRejectsFloorOutsideBuilding() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(2, FLOORS)));
    }

    @Test
    public void submitRequestRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(null));
    }

    @Test
    public void wrongRequestDoesNotUseAnId() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, FLOORS + 40)));
        assertEquals(2, service.submitRequest(new TripRequest(1, 4)));
    }

    // ================= assignElevator =================

    @Test
    public void commandGoesToNearestElevator() {
        service.reportStatus(elevator("A", 9));
        service.reportStatus(elevator("B", 3));
        service.reportStatus(elevator("C", 0));

        String chosen = service.assignElevator(new TripRequest(4, 8), 7);

        assertEquals("B", chosen);
        assertEquals("B", client.attempts);     // only B was tried
        assertEquals(7, client.lastRequestId);
    }

    @Test
    public void tieKeepsFirstElevator() {
        // A and B are both 2 floors away from floor 4
        service.reportStatus(elevator("A", 2));
        service.reportStatus(elevator("B", 6));

        assertEquals("A", service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("A", client.attempts);
    }

    @Test
    public void fullElevatorIsSkipped() {
        service.reportStatus(elevatorWithLoad("A", 4, CAPACITY));       // load == capacity
        service.reportStatus(elevator("B", 7));

        assertEquals("B", service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("B", client.attempts);     // A was never tried
    }

    @Test
    public void elevatorWithOneFreePlaceIsChosen() {
        service.reportStatus(elevatorWithLoad("A", 4, CAPACITY - 1));   // one place left
        service.reportStatus(elevator("B", 7));

        assertEquals("A", service.assignElevator(new TripRequest(4, 8), 1));
    }

    @Test
    public void refusedElevatorIsReplacedByNextNearest() {
        service.reportStatus(elevator("A", 4));
        service.reportStatus(elevator("B", 6));
        service.reportStatus(elevator("C", 9));
        client.refuse = "A";

        assertEquals("B", service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("AB", client.attempts);    // first A (refused), then B
    }

    @Test
    public void twoRefusalsGoToThirdElevator() {
        service.reportStatus(elevator("A", 4));
        service.reportStatus(elevator("B", 6));
        service.reportStatus(elevator("C", 9));
        client.refuse = "AB";

        assertEquals("C", service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("ABC", client.attempts);
    }

    @Test
    public void allRefuseThrows() {
        service.reportStatus(elevator("A", 4));
        service.reportStatus(elevator("B", 6));
        client.refuse = "AB";

        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("AB", client.attempts);    // both were tried before giving up
    }

    @Test
    public void noElevatorsThrows() {
        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("", client.attempts);      // nobody was tried
    }

    @Test
    public void allFullThrows() {
        service.reportStatus(elevatorWithLoad("A", 2, CAPACITY));
        service.reportStatus(elevatorWithLoad("B", 6, CAPACITY));

        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
        assertEquals("", client.attempts);
    }

    // ================= reportStatus / getElevators =================

    @Test
    public void noElevatorsAtStart() {
        assertEquals(0, service.getElevators().length);
    }

    @Test
    public void reportStatusSavesElevator() {
        service.reportStatus(elevator("C", 5));

        ElevatorStatus[] elevators = service.getElevators();

        assertEquals(1, elevators.length);
        assertEquals("C", elevators[0].getId());
        assertEquals(5, elevators[0].getFloor());
    }

    @Test
    public void newReportReplacesOldOne() {
        service.reportStatus(elevator("A", 2));
        service.reportStatus(elevator("A", 6));

        ElevatorStatus[] elevators = service.getElevators();

        assertEquals(1, elevators.length);
        assertEquals(6, elevators[0].getFloor());
    }

    @Test
    public void reportStatusRejectsWrongId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("Z", 0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("AB", 0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("", 0)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator(null, 0)));

        assertEquals(0, service.getElevators().length);
    }

    @Test
    public void reportStatusRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(null));
    }

    // ================= isAlive =================

    @Test
    public void elevatorIsAliveAfterReport() {
        service.reportStatus(elevator("A", 0));

        assertTrue(service.isAlive("A"));
    }

    @Test
    public void elevatorThatNeverReportedIsNotAlive() {
        service.reportStatus(elevator("A", 0));

        assertFalse(service.isAlive("B"));
    }

    // ================= getConfig / setConfig =================

    @Test
    public void getConfigReturnsStartingConfig() {
        assertEquals(config, service.getConfig());
    }

    @Test
    public void submitRequestUsesNewConfig() {
        int newFloors = 30;
        int floorOnlyInNewBuilding = 20;

        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, floorOnlyInNewBuilding)));

        service.setConfig(new Config(ELEVATORS, newFloors, STRATEGY));

        assertEquals(1, service.submitRequest(new TripRequest(0, floorOnlyInNewBuilding)));
    }

    @Test
    public void setConfigRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.setConfig(null));
    }
}
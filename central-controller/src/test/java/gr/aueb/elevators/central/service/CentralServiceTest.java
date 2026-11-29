package gr.aueb.elevators.central.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.registry.ElevatorRegistry;

// Κλάση test για την CentralService
public class CentralServiceTest {

    // Ψεύτικος ElevatorClient: ΔΕΝ στέλνει τίποτα στο δίκτυο.
    // Απαντάει "OK" σε όλους, εκτός από τα γράμματα που βάζουμε στο refuse.
    private static class FakeClient extends ElevatorClient {
        String refuse = "";      // π.χ. "AB" σημαίνει ότι οι A και B αρνούνται
        String lastSentTo = "";  // σε ποιον στάλθηκε η τελευταία εντολή
        int lastRequestId = 0;   // ποιος αριθμός αιτήματος στάλθηκε

        @Override
        public boolean send(ElevatorStatus elevator, int requestId, int from, int to) {
            lastSentTo = elevator.getId();
            lastRequestId = requestId;
            return !refuse.contains(elevator.getId());
        }
    }

    // Κτίριο με 4 ανελκυστήρες και 10 ορόφους (0 έως 9)
    private Config config = new Config(4, 10, "nearest");
    private ElevatorRegistry registry = new ElevatorRegistry();
    private FakeClient client = new FakeClient();

    // Το αντικείμενο που ελέγχουμε, με τον ψεύτικο client
    private CentralService service = new CentralService(registry, config, client);

    // Βοηθητική μέθοδος: φτιάχνει έναν ανελκυστήρα με γράμμα, όροφο, άτομα και χωρητικότητα
    private ElevatorStatus elevator(String id, int floor, int load, int capacity) {
        ElevatorStatus e = new ElevatorStatus(id, "http://localhost", floor, capacity);
        e.setLoad(load);
        return e;
    }

    // Τεστ 1: τα αιτήματα παίρνουν αριθμούς 1, 2, 3 με τη σειρά
    @Test
    public void requestIdsStartFromOneAndIncrease() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));
        assertEquals(2, service.submitRequest(new TripRequest(3, 1)));
        assertEquals(3, service.submitRequest(new TripRequest(9, 0)));
    }

    // Τεστ 2: όροφος που δεν υπάρχει στο κτίριο δίνει εξαίρεση
    @Test
    public void submitRequestRejectsFloorOutsideBuilding() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(2, 10)));
    }

    // Τεστ 3: αν δεν υπάρχει αίτημα (null), δίνει εξαίρεση
    @Test
    public void submitRequestRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(null));
    }

    // Τεστ 4: ένα λάθος αίτημα δεν "τρώει" αριθμό
    @Test
    public void wrongRequestDoesNotUseAnId() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, 50)));
        assertEquals(2, service.submitRequest(new TripRequest(1, 4)));
    }

    // Τεστ 5: η εντολή πηγαίνει στον πιο κοντινό, με τον σωστό αριθμό αιτήματος
    @Test
    public void commandGoesToNearestElevator() {
        service.reportStatus(elevator("A", 9, 0, 8));
        service.reportStatus(elevator("B", 3, 0, 8));
        service.reportStatus(elevator("C", 0, 0, 8));

        String chosen = service.assignElevator(new TripRequest(4, 8), 7);

        assertEquals("B", chosen);
        assertEquals("B", client.lastSentTo);
        assertEquals(7, client.lastRequestId);
    }

    // Τεστ 6: ο γεμάτος ανελκυστήρας προσπερνιέται
    @Test
    public void fullElevatorIsSkipped() {
        service.reportStatus(elevator("A", 4, 8, 8));   // γεμάτος
        service.reportStatus(elevator("B", 7, 1, 8));

        assertEquals("B", service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 7: αν ο πιο κοντινός αρνηθεί, η εντολή πηγαίνει στον επόμενο
    @Test
    public void refusedElevatorIsReplacedByNextNearest() {
        service.reportStatus(elevator("A", 4, 0, 8));   // ο πιο κοντινός
        service.reportStatus(elevator("B", 6, 0, 8));   // ο δεύτερος
        service.reportStatus(elevator("C", 9, 0, 8));   // ο τρίτος

        client.refuse = "A";   // ο A λέει "όχι"

        assertEquals("B", service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 8: αν αρνηθούν οι δύο πρώτοι, πηγαίνει στον τρίτο
    @Test
    public void twoRefusalsGoToThirdElevator() {
        service.reportStatus(elevator("A", 4, 0, 8));
        service.reportStatus(elevator("B", 6, 0, 8));
        service.reportStatus(elevator("C", 9, 0, 8));

        client.refuse = "AB";

        assertEquals("C", service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 9: αν αρνηθούν όλοι, δίνει εξαίρεση
    @Test
    public void allRefuseThrows() {
        service.reportStatus(elevator("A", 4, 0, 8));
        service.reportStatus(elevator("B", 6, 0, 8));

        client.refuse = "AB";

        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 10: αν δεν έχει αναφερθεί κανένας ανελκυστήρας, δίνει εξαίρεση
    @Test
    public void noElevatorsThrows() {
        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 11: αν όλοι είναι γεμάτοι, δίνει εξαίρεση
    @Test
    public void allFullThrows() {
        service.reportStatus(elevator("A", 2, 8, 8));
        service.reportStatus(elevator("B", 6, 10, 10));

        assertThrows(IllegalStateException.class,
                () -> service.assignElevator(new TripRequest(4, 8), 1));
    }

    // Τεστ 12: στην αρχή δεν υπάρχει κανένας ανελκυστήρας
    @Test
    public void noElevatorsAtStart() {
        assertEquals(0, service.getElevators().length);
    }

    // Τεστ 13: σωστή κατάσταση αποθηκεύεται και φαίνεται στη getElevators
    @Test
    public void reportStatusSavesElevator() {
        service.reportStatus(elevator("C", 5, 0, 8));

        ElevatorStatus[] elevators = service.getElevators();

        assertEquals(1, elevators.length);
        assertEquals("C", elevators[0].getId());
        assertEquals(5, elevators[0].getFloor());
    }

    // Τεστ 14: νέα αναφορά του ίδιου ανελκυστήρα αντικαθιστά την παλιά
    @Test
    public void newReportReplacesOldOne() {
        service.reportStatus(elevator("A", 2, 0, 8));
        service.reportStatus(elevator("A", 6, 0, 8));

        ElevatorStatus[] elevators = service.getElevators();

        assertEquals(1, elevators.length);
        assertEquals(6, elevators[0].getFloor());
    }

    // Τεστ 15: λάθος γράμματα δίνουν εξαίρεση και δεν αποθηκεύονται
    @Test
    public void reportStatusRejectsWrongId() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("Z", 0, 0, 8)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("AB", 0, 0, 8)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("", 0, 0, 8)));
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator(null, 0, 0, 8)));

        assertEquals(0, service.getElevators().length);
    }

    // Τεστ 16: αν δεν υπάρχει κατάσταση (null), δίνει εξαίρεση
    @Test
    public void reportStatusRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(null));
    }

    // Τεστ 17: ανελκυστήρας που μόλις έστειλε κατάσταση είναι ζωντανός
    @Test
    public void elevatorIsAliveAfterReport() {
        service.reportStatus(elevator("A", 0, 0, 8));

        assertTrue(service.isAlive("A"));
    }

    // Τεστ 18: ανελκυστήρας που δεν έχει στείλει ποτέ κατάσταση δεν είναι ζωντανός
    @Test
    public void elevatorThatNeverReportedIsNotAlive() {
        service.reportStatus(elevator("A", 0, 0, 8));

        assertFalse(service.isAlive("B"));
    }

    // ================= getConfig / setConfig =================

    // Τεστ 19: η getConfig επιστρέφει τις αρχικές ρυθμίσεις
    @Test
    public void getConfigReturnsStartingConfig() {
        assertEquals(config, service.getConfig());
    }

    // Τεστ 20: μετά την αλλαγή ρυθμίσεων, ο έλεγχος ορόφων χρησιμοποιεί τις νέες
    @Test
    public void submitRequestUsesNewConfig() {
        // Με 10 ορόφους ο 20 δεν υπάρχει
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, 20)));

        // Με 30 ορόφους υπάρχει
        service.setConfig(new Config(4, 30, "nearest"));
        assertEquals(1, service.submitRequest(new TripRequest(0, 20)));
    }

    // Τεστ 21: αν δεν υπάρχουν ρυθμίσεις (null), δίνει εξαίρεση
    @Test
    public void setConfigRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.setConfig(null));
    }
}
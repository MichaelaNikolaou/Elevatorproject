package gr.aueb.elevators.central.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

// Κλάση test για την ElevatorStatus
public class ElevatorStatusTest {

    // Τεστ 1: ο άδειος κατασκευαστής βάζει τις αρχικές τιμές των πεδίων
    @Test
    public void emptyConstructorHasDefaultValues() {
        // Φτιάχνουμε αντικείμενο με τον άδειο κατασκευαστή
        ElevatorStatus status = new ElevatorStatus();

        // Τα String ξεκινάνε ως null (δεν έχουν πάρει τιμή)
        assertNull(status.getId());
        assertNull(status.getUrl());

        // Ξεκινάει ακίνητος (οι αρχικές τιμές που γράψαμε στα πεδία)
        assertEquals(Direction.IDLE, status.getDirection());
        assertEquals(ElevatorState.IDLE, status.getState());

        // Τα int χωρίς αρχική τιμή ξεκινάνε ως 0
        assertEquals(0, status.getFloor());
        assertEquals(0, status.getCapacity());

        // Άδειος, χωρίς αιτήματα, χωρίς επόμενη στάση
        assertEquals(0, status.getLoad());
        assertEquals(0, status.getActiveRequests());
        assertEquals(-1, status.getNextStop());
    }

    // Τεστ 2: ο κατασκευαστής με παραμέτρους βάζει σωστά τις τιμές που του δίνουμε
    @Test
    public void constructorSetsGivenValues() {
        // Φτιάχνουμε ανελκυστήρα A, στον όροφο 3, που χωράει 8 άτομα
        ElevatorStatus status = new ElevatorStatus("A", "http://localhost:8081", 3, 8);

        // Ελέγχουμε ότι μπήκαν οι τιμές που δώσαμε
        assertEquals("A", status.getId());
        assertEquals("http://localhost:8081", status.getUrl());
        assertEquals(3, status.getFloor());
        assertEquals(8, status.getCapacity());
    }

    // Τεστ 3: ο κατασκευαστής με παραμέτρους κρατάει τις αρχικές τιμές στα υπόλοιπα πεδία
    @Test
    public void constructorKeepsStartingValues() {
        ElevatorStatus status = new ElevatorStatus("B", "http://localhost:8082", 0, 10);

        // Ξεκινάει άδειος
        assertEquals(0, status.getLoad());
        // Ξεκινάει ακίνητος
        assertEquals(Direction.IDLE, status.getDirection());
        assertEquals(ElevatorState.IDLE, status.getState());
        // Χωρίς αιτήματα
        assertEquals(0, status.getActiveRequests());
        // Χωρίς επόμενη στάση (-1)
        assertEquals(-1, status.getNextStop());
    }

    // Τεστ 4: κάθε setter αλλάζει την τιμή και ο αντίστοιχος getter τη διαβάζει σωστά
    @Test
    public void settersChangeValues() {
        ElevatorStatus status = new ElevatorStatus();

        // Αλλάζουμε όλες τις τιμές με τους setters
        status.setId("C");
        status.setUrl("http://localhost:8083");
        status.setFloor(7);
        status.setDirection(Direction.UP);
        status.setElevatorState(ElevatorState.MOVING);
        status.setLoad(4);
        status.setCapacity(12);
        status.setActiveRequests(2);
        status.setNextStop(9);

        // Ελέγχουμε ότι οι getters επιστρέφουν τις νέες τιμές
        assertEquals("C", status.getId());
        assertEquals("http://localhost:8083", status.getUrl());
        assertEquals(7, status.getFloor());
        assertEquals(Direction.UP, status.getDirection());
        assertEquals(ElevatorState.MOVING, status.getState());
        assertEquals(4, status.getLoad());
        assertEquals(12, status.getCapacity());
        assertEquals(2, status.getActiveRequests());
        assertEquals(9, status.getNextStop());
    }

    // Τεστ 5: μια τιμή αλλάζει σωστά και όταν την αλλάξουμε δεύτερη φορά
    @Test
    public void valueCanChangeMoreThanOnce() {
        ElevatorStatus status = new ElevatorStatus("D", "http://localhost:8084", 0, 8);

        // Ο ανελκυστήρας ανεβαίνει στον όροφο 5
        status.setFloor(5);
        assertEquals(5, status.getFloor());

        // Μετά κατεβαίνει στον όροφο 2
        status.setFloor(2);
        assertEquals(2, status.getFloor());
    }

    // Τεστ 6: το toString περιέχει τις βασικές πληροφορίες
    @Test
    public void toStringContainsMainInfo() {
        ElevatorStatus status = new ElevatorStatus("A", "http://localhost:8081", 3, 8);
        status.setLoad(2);

        // Παίρνουμε το κείμενο που τυπώνεται
        String text = status.toString();

        // Ελέγχουμε ότι μέσα υπάρχουν το γράμμα, ο όροφος, τα άτομα και η χωρητικότητα
        assertTrue(text.contains("Elevator A"));
        assertTrue(text.contains("floor 3"));
        assertTrue(text.contains("load 2"));
        assertTrue(text.contains("maximum capacity 8"));
    }
}

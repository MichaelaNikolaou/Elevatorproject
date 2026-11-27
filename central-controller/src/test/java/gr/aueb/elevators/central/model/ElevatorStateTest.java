package gr.aueb.elevators.central.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

// Κλάση test για το ElevatorState
public class ElevatorStateTest {

    // Τεστ 1: το enum έχει ακριβώς 5 καταστάσεις
    @Test
    public void hasFiveStates() {
        // values() επιστρέφει πίνακα με όλες τις τιμές του enum
        ElevatorState[] states = ElevatorState.values();

        // Πρέπει να είναι 5
        assertEquals(5, states.length);
    }

    // Τεστ 2: οι καταστάσεις είναι στη σωστή σειρά
    @Test
    public void statesAreInCorrectOrder() {
        ElevatorState[] states = ElevatorState.values();

        // Ελέγχουμε κάθε θέση του πίνακα
        assertEquals(ElevatorState.IDLE, states[0]);
        assertEquals(ElevatorState.MOVING, states[1]);
        assertEquals(ElevatorState.DOORS_OPENING, states[2]);
        assertEquals(ElevatorState.DOORS_OPEN, states[3]);
        assertEquals(ElevatorState.DOORS_CLOSING, states[4]);
    }

    // Τεστ 3: κάθε κατάσταση έχει το σωστό όνομα (αυτό που θα φαίνεται στο JSON)
    @Test
    public void statesHaveCorrectNames() {
        // name() επιστρέφει το όνομα της τιμής ως κείμενο
        assertEquals("IDLE", ElevatorState.IDLE.name());
        assertEquals("MOVING", ElevatorState.MOVING.name());
        assertEquals("DOORS_OPENING", ElevatorState.DOORS_OPENING.name());
        assertEquals("DOORS_OPEN", ElevatorState.DOORS_OPEN.name());
        assertEquals("DOORS_CLOSING", ElevatorState.DOORS_CLOSING.name());
    }

    // Τεστ 4: από κείμενο παίρνουμε τη σωστή κατάσταση (όπως όταν διαβάζεται JSON)
    @Test
    public void textBecomesState() {
        // valueOf("...") μετατρέπει κείμενο σε τιμή του enum
        assertEquals(ElevatorState.MOVING, ElevatorState.valueOf("MOVING"));
        assertEquals(ElevatorState.DOORS_OPEN, ElevatorState.valueOf("DOORS_OPEN"));
    }

    // Τεστ 5: λάθος κείμενο δίνει εξαίρεση
    @Test
    public void wrongTextThrowsException() {
        // Κατάσταση που δεν υπάρχει
        assertThrows(IllegalArgumentException.class, () -> ElevatorState.valueOf("FLYING"));

        // Σωστή λέξη αλλά με πεζά γράμματα (η Java ξεχωρίζει κεφαλαία/πεζά)
        assertThrows(IllegalArgumentException.class, () -> ElevatorState.valueOf("moving"));
    }
}    

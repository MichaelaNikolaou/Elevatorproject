package gr.aueb.elevators.evaluation.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Tεστ για την κλάση ElevatorEvent
 * Eλέγχουμε κάθε κανόνα του construction ξεχωριστά,
 * τόσο για έγκυρες όσο και για μία έγκυρες τιμές με έμφαση στις οριακές περιπτώσεις
 */
class ElevatorEventTest {
    private static final EventType VALID_TYPE = EventType.values()[0];

    /** Με έγκυρα δεδομένα το αντικείμενο δημιουργείται και τα getters επιστρέφουν ό,τι δόθηκε. */
    @Test 
    void validEvent_isCreatedSuccessfully() {
        ElevatorEvent event = new ElevatorEvent("A", VALID_TYPE, 3, 1000L);
        
        assertEquals("A", event.elevator());
        assertEquals(VALID_TYPE, event.type());
        assertEquals(3, event.floor());
        assertEquals(1000L, event.timestamp());
    }

    // Οριακές τιμές για τον όροφο(κανόνας: floor < 0)
    
    
    /** Όριο 0: πρέπει να γίνεται δεκτό. Πιάνει το λάθος να γραφτεί <=0 αντί για <0. */
    @Test 
    void floorZero_isAllowed() {
        ElevatorEvent event = new ElevatorEvent("A", VALID_TYPE, 0, 1000L);

        assertEquals(0, event.floor());
    }

    /** Όριο -1: η πρώτη μη έγκυρη τιμή. Ελέγχουμε τύπο εξαίρεσης και μήνυμα. */
    @Test 
    void negativeFloor_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new ElevatorEvent("A", VALID_TYPE, -1, 1000L));

        assertEquals("Ο όροφος δεν μπορεί να είναι αρνητικός", ex.getMessage());
    }

    //έλεγχοι για τον ανελκυστήρα(κανόνας null ή blank)
    // Δοκιμάζουμε και τισ τρεις εισόδους που ενεργοποιούν τον έλεγχο,
    //ώστε να πιαστεί η αφαίρεση του null check ή του isBlank().
    
    
    /** null: ελέγχουμε και το μήνυμα. Χρησιμοποιούμε contains γιατί το αρχικό μήνυμα έχει κενό στο τέλος. */
    @Test
    void nullElevator_throwsException() {
        IllegalArgumentException ex =assertThrows(IllegalArgumentException.class,
            () -> new ElevatorEvent(null, VALID_TYPE, 1, 1000L));

        assertTrue(ex.getMessage().contains("Λείπει το γράμμα"));
    }

    
    /** Μόνο κενά: πιάνεται από το isBlank(). */
    @Test
    void blankElevator_throwsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new ElevatorEvent("  ", VALID_TYPE, 1, 1000L));
    }

    
    /** Κενό string: πιάνεται επίσης από το isBlank(). */
    @Test
    void emptyElevator_throwsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new ElevatorEvent("", VALID_TYPE, 1, 1000L));
    }

    
    //Έλεγχος για τον τύπο του γεγονότος

    /** null type: έλεγχος ότι η εξαίρεση έχει το αναμενόμενο μήνυμα. */
    @Test 
    void nullType_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new ElevatorEvent("A", null, 1, 1000L));

        assertEquals("Λείπει το είδος του γεγονότος", ex.getMessage());
    }

    
    //Ισότητα
    /** Δύο γεγονότα με τα ίδια παιδιά πρέπει να είναι ίσα και να έχουν ίδιο hashcode. */
    @Test 
    void equalEvents_areEqual() {
        ElevatorEvent e1 = new ElevatorEvent("A", VALID_TYPE, 2, 500L);
        ElevatorEvent e2 = new ElevatorEvent("A", VALID_TYPE, 2, 500L);

        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }
    
}

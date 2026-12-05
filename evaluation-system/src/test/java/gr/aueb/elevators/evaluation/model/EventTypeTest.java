package gr.aueb.elevators.evaluation.model;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/* Τεστ για το enum EventType */
class EventTypeTest {

    // Το enum έχει ακριβώς 3 τιμές
    @Test 
    void hasExactlyThreeValues() {
        assertEquals(3, EventType.values().length);
    }

    // Οι τιμές intro είναι με τη σωστή σειρά
    @Test 
    void valuesAreInExpectedOrder() {
        assertArrayEquals(
            new EventType[]{
                EventType.ARRIVED,
                EventType.DOORS_OPEN,
                EventType.DOORS_CLOSED
            },
            EventType.values());
    }

    // Το valueOf επιστρέφει τη σωστή τιμή για κάθε όνομα
    @Test 
    void valueOfReturnsCorrectConstant() {
        assertEquals(EventType.ARRIVED, EventType.valueOf("ARRIVED"));
        assertEquals(EventType.DOORS_OPEN, EventType.valueOf("DOORS_OPEN"));
        assertEquals(EventType.DOORS_CLOSED, EventType.valueOf("DOORS_CLOSED"));
    }

    // Άγνωστο όνομα πετάει IllegalArgumentException
    @Test 
    void valueOfThrowsForUnknownName() {
        assertThrows(IllegalArgumentException.class, () -> EventType.valueOf("UNKNOWN"));
    }

    // To name() κάθε τιμής οδηγεί πίσω στην ίδια τιμή
    @Test 
    void nameMatchesConstant() {
        Arrays.stream(EventType.values())
                .forEach(type -> assertEquals(type, EventType.valueOf(type.name())));
    }

    // Οι θέσεις (ordinal) των τιμών δεν έχουν αλλάξει
    @Test 
    void ordinalsAreStable() {
        assertEquals(0, EventType.ARRIVED.ordinal());
        assertEquals(1, EventType.DOORS_OPEN.ordinal());
        assertEquals(2, EventType.DOORS_CLOSED.ordinal());
    }
    
}

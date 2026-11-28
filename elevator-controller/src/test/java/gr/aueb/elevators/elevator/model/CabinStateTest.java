package gr.aueb.elevators.elevator.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CabinStateTest {

    @Test
    void hasExactlyFiveValues() {
        assertEquals(5, CabinState.values().length);
    }

    @Test
    void namesAreTheOnesAgreedInTheInterface() {
        // These names are sent in the JSON, so they must be written exactly like this.
        assertEquals("IDLE", CabinState.IDLE.name());
        assertEquals("MOVING", CabinState.MOVING.name());
        assertEquals("DOORS_OPENING", CabinState.DOORS_OPENING.name());
        assertEquals("DOORS_OPEN", CabinState.DOORS_OPEN.name());
        assertEquals("DOORS_CLOSING", CabinState.DOORS_CLOSING.name());
    }

    @Test
    void valueOfFindsTheStateFromText() {
        assertEquals(CabinState.DOORS_OPEN, CabinState.valueOf("DOORS_OPEN"));
    }
}


package gr.aueb.elevators.central.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DirectionTest {

    @Test
    void hasExactlyThreeValues() {
        // UP, DOWN and IDLE
        assertEquals(3, Direction.values().length);
    }

    @Test
    void valuesMatchTheNamesOfTheInterface() {
        // The names are sent as text in the JSON, so they must be exactly these
        assertEquals(Direction.UP, Direction.valueOf("UP"));
        assertEquals(Direction.DOWN, Direction.valueOf("DOWN"));
        assertEquals(Direction.IDLE, Direction.valueOf("IDLE"));
    }

    @Test
    void rejectsUnknownName() {
        // Any other text is not a valid direction
        assertThrows(IllegalArgumentException.class, () -> Direction.valueOf("SIDEWAYS"));
    }
}


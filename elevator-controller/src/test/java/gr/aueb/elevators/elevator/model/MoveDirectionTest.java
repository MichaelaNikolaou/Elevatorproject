package gr.aueb.elevators.elevator.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MoveDirectionTest {

    @Test
    void hasExactlyThreeValues() {
        assertEquals(3, MoveDirection.values().length);
    }

    @Test
    void namesAreTheOnesAgreedInTheInterface() {
        // These names are sent in the JSON, so they must be written exactly like this.
        assertEquals("UP", MoveDirection.UP.name());
        assertEquals("DOWN", MoveDirection.DOWN.name());
        assertEquals("IDLE", MoveDirection.IDLE.name());
    }

    @Test
    void valueOfFindsTheDirectionFromText() {
        assertEquals(MoveDirection.UP, MoveDirection.valueOf("UP"));
        assertEquals(MoveDirection.DOWN, MoveDirection.valueOf("DOWN"));
    }
}


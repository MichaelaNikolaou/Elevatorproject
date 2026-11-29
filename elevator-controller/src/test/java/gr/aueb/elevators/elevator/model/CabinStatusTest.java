package gr.aueb.elevators.elevator.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CabinStatusTest {

    private CabinStatus sample() {
        return new CabinStatus("C", "http://localhost:9003", 3, MoveDirection.UP,
                CabinState.MOVING, 1, 8, 2, 7);
    }

    @Test
    void gettersReturnTheValuesGivenInTheConstructor() {
        CabinStatus status = sample();

        assertEquals("C", status.getId());
        assertEquals("http://localhost:9003", status.getUrl());
        assertEquals(3, status.getFloor());
        assertEquals(MoveDirection.UP, status.getDirection());
        assertEquals(CabinState.MOVING, status.getState());
        assertEquals(1, status.getLoad());
        assertEquals(8, status.getCapacity());
        assertEquals(2, status.getActiveRequests());
        assertEquals(7, status.getNextStop());
    }

    @Test
    void nextStopCanBeMinusOneWhenThereIsNoStop() {
        CabinStatus status = new CabinStatus("A", "http://localhost:9001", 0,
                MoveDirection.IDLE, CabinState.IDLE, 0, 8, 0, -1);

        assertEquals(-1, status.getNextStop());
    }

    @Test
    void toStringShowsTheMainInformation() {
        String text = sample().toString();

        assertTrue(text.contains("Elevator C"));
        assertTrue(text.contains("floor 3"));
        assertTrue(text.contains("UP"));
        assertTrue(text.contains("MOVING"));
        assertTrue(text.contains("next stop 7"));
    }
}

            
        
package gr.aueb.elevators.elevator.devices;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.model.CabinState;
import gr.aueb.elevators.elevator.model.CabinStatus;
import gr.aueb.elevators.elevator.model.MoveDirection;
import gr.aueb.elevators.elevator.testutil.Console;
import org.junit.jupiter.api.Test;

class DisplayTest {

    private CabinStatus status(int floor, MoveDirection direction, CabinState state, int load, int nextStop) {
        return new CabinStatus("C", "http://localhost:9003", floor, direction, state, load, 8, load, nextStop);
    }

    @Test
    void showsTheFloorTheStateAndTheNextStop() {
        Display display = new Display();

        String output = Console.capture(() ->
                display.show(status(3, MoveDirection.UP, CabinState.MOVING, 1, 7)));

        assertTrue(output.contains("[Elevator C]"));
        assertTrue(output.contains("floor 3"));
        assertTrue(output.contains("UP"));
        assertTrue(output.contains("MOVING"));
        assertTrue(output.contains("load 1/8"));
        assertTrue(output.contains("next stop: 7"));
    }

    @Test
    void showsADashWhenThereIsNoNextStop() {
        Display display = new Display();

        String output = Console.capture(() ->
                display.show(status(0, MoveDirection.IDLE, CabinState.IDLE, 0, -1)));

        assertTrue(output.contains("next stop: -"));
    }

    @Test
    void doesNotPrintTheSameLineTwice() {
        Display display = new Display();
        CabinStatus same = status(2, MoveDirection.UP, CabinState.MOVING, 1, 5);

        String output = Console.capture(() -> {
            display.show(same);
            display.show(same);
            display.show(same);
        });

        assertEquals(1, output.strip().split("\\R").length);
    }

    @Test
    void printsAgainWhenSomethingChanges() {
        Display display = new Display();

        String output = Console.capture(() -> {
            display.show(status(2, MoveDirection.UP, CabinState.MOVING, 1, 5));
            display.show(status(3, MoveDirection.UP, CabinState.MOVING, 1, 5));
        });

        assertEquals(2, output.strip().split("\\R").length);
        assertTrue(output.contains("floor 2"));
        assertTrue(output.contains("floor 3"));
    }
}

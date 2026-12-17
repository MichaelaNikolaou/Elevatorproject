package gr.aueb.elevators.elevator.devices;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.model.MoveDirection;
import org.junit.jupiter.api.Test;

class MotorTest {

    @Test
    void isNotRunningAtTheBeginning() {
        assertFalse(new Motor().isRunning());
    }

    @Test
    void movingOneFloorTakesAsLongAsTheFloorTime() {
        Motor motor = new Motor();

        long start = System.nanoTime();
        motor.moveOneFloor(MoveDirection.UP, 50);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertTrue(elapsedMs >= 40, "it should wait about 50 ms, but waited " + elapsedMs);
    }

    @Test
    void isNotRunningAfterTheMovementEnds() {
        Motor motor = new Motor();

        motor.moveOneFloor(MoveDirection.DOWN, 5);

        assertFalse(motor.isRunning());
    }

    @Test
    void anInterruptedThreadStopsWaitingAndKeepsTheInterruptSignal() {
        Motor motor = new Motor();
        Thread.currentThread().interrupt();   // we interrupt the thread before the movement

        long start = System.nanoTime();
        motor.moveOneFloor(MoveDirection.UP, 5000);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        boolean stillInterrupted = Thread.interrupted();   // this also clears the signal

        assertTrue(elapsedMs < 1000, "it should not wait 5 seconds");
        assertTrue(stillInterrupted);
        assertFalse(motor.isRunning());
    }
}


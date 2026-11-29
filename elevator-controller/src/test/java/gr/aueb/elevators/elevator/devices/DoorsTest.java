package gr.aueb.elevators.elevator.devices;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DoorsTest {

    @Test
    void startsClosed() {
        assertFalse(new Doors().isOpen());
    }

    @Test
    void openMakesTheDoorsOpen() {
        Doors doors = new Doors();

        doors.open(5);

        assertTrue(doors.isOpen());
    }

    @Test
    void closeMakesTheDoorsClosedAgain() {
        Doors doors = new Doors();
        doors.open(5);

        doors.close(5);

        assertFalse(doors.isOpen());
    }

    @Test
    void stayOpenDoesNotChangeTheState() {
        Doors doors = new Doors();
        doors.open(5);

        doors.stayOpen(5);

        assertTrue(doors.isOpen());
    }

    @Test
    void openingTakesAsLongAsTheDoorTime() {
        Doors doors = new Doors();

        long start = System.nanoTime();
        doors.open(50);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        assertTrue(elapsedMs >= 40, "it should wait about 50 ms, but waited " + elapsedMs);
    }

    @Test
    void anInterruptedThreadKeepsTheInterruptSignal() {
        Doors doors = new Doors();
        Thread.currentThread().interrupt();

        doors.stayOpen(5000);
        boolean stillInterrupted = Thread.interrupted();   // this also clears the signal

        assertTrue(stillInterrupted);
    }
}

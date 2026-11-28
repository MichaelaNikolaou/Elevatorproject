package gr.aueb.elevators.elevator;

import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.testutil.Console;
import java.io.IOException;
import java.net.ServerSocket;
import org.junit.jupiter.api.Test;

// We only test the cases where main() stops immediately, so no elevator keeps running after the test.
class ElevatorMainTest {

    @Test
    void withoutArgumentsItPrintsTheUsage() {
        String output = Console.capture(() -> ElevatorMain.main(new String[] {}));

        assertTrue(output.contains("Usage"));
    }

    @Test
    void aLetterOutsideAToTPrintsTheUsage() {
        String output = Console.capture(() -> ElevatorMain.main(new String[] {"Z"}));

        assertTrue(output.contains("Usage"));
    }

    @Test
    void aNumberInsteadOfALetterPrintsTheUsage() {
        String output = Console.capture(() -> ElevatorMain.main(new String[] {"5"}));

        assertTrue(output.contains("Usage"));
    }

    @Test
    void moreThanOneLetterPrintsTheUsage() {
        String output = Console.capture(() -> ElevatorMain.main(new String[] {"AB"}));

        assertTrue(output.contains("Usage"));
    }

    @Test
    void ifThePortIsUsedItTellsWhichPortAndStops() throws IOException {
        // Elevator T uses the port 9020. We take the port first, so the start must fail.
        // (If something else already uses it, the result is the same.)
        ServerSocket blocker = null;
        try {
            blocker = new ServerSocket(9020);
        } catch (IOException alreadyUsed) {
            // fine: the port is not free
        }

        String output;
        try {
            output = Console.capture(() -> ElevatorMain.main(new String[] {"t"}));
        } finally {
            if (blocker != null) {
                blocker.close();
            }
        }

        assertTrue(output.contains("Can not start on port 9020"));
    }
}


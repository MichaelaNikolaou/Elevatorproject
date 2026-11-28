package gr.aueb.elevators.elevator.testutil;

import java.util.function.BooleanSupplier;

// Helper for the tests: waits until something becomes true.
public class Wait {

    // Checks the condition every 5 ms. Returns true as soon as it is true,
    // or false if it is still false after timeoutMs milliseconds.
    public static boolean until(BooleanSupplier condition, long timeoutMs) {
        long end = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < end) {
            if (condition.getAsBoolean()) {
                return true;
            }
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return condition.getAsBoolean();
    }
}


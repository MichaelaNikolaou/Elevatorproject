package gr.aueb.elevators.elevator.devices;

// Simulated doors. They only wait as long as real doors would need.
public class Doors {

    private boolean open = false;

    // Opens the doors (takes doorTimeMs milliseconds).
    public void open(int doorTimeMs) {
        pause(doorTimeMs);
        open = true;
    }

    // Keeps the doors open so the passengers can get in and out.
    public void stayOpen(int doorTimeMs) {
        pause(doorTimeMs);
    }

    // Closes the doors (takes doorTimeMs milliseconds).
    public void close(int doorTimeMs) {
        pause(doorTimeMs);
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    // Waits for the given time.
    private void pause(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}


package gr.aueb.elevators.elevator.devices;

import gr.aueb.elevators.elevator.model.MoveDirection;

// A simulated motor. It does not move anything, it only waits as long as a real motor would need.
public class Motor {

    private boolean running = false;

    // Moves the elevator one floor and waits floorTimeMs milliseconds.
    public void moveOneFloor(MoveDirection direction, int floorTimeMs) {
        running = true;
        try {
            Thread.sleep(floorTimeMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        running = false;
    }

    public boolean isRunning() {
        return running;
    }
}

package gr.aueb.elevators.elevator.model;

// The settings of one elevator. They can be changed while the program runs (PUT /config).
public class CabinConfig {

    // Ports and addresses that were agreed for all programs.
    public static final String DEFAULT_CENTRAL_URL = "http://localhost:8000";
    public static final String DEFAULT_EVALUATION_URL = "http://localhost:7000";

    private int floorTimeMs = 1000;   // time to move one floor
    private int doorTimeMs = 500;     // time to open (or close) the doors
    private int capacity = 8;         // maximum number of passengers
    private int floors = 30;          // the building has floors 0 .. floors-1

    // The port of an elevator is 9000 + position of its letter: A=9001, B=9002, C=9003...
    public static int portFor(String id) {
        return 9000 + (id.charAt(0) - 'A' + 1);
    }

    // Changes only the values that are not null. If any value is wrong, nothing changes.
    public synchronized void update(Integer newFloorTimeMs, Integer newDoorTimeMs,
                                    Integer newCapacity, Integer newFloors) {
        if (newFloorTimeMs != null && newFloorTimeMs <= 0) {
            throw new IllegalArgumentException("floorTimeMs must be positive");
        }
        if (newDoorTimeMs != null && newDoorTimeMs <= 0) {
            throw new IllegalArgumentException("doorTimeMs must be positive");
        }
        if (newCapacity != null && newCapacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (newFloors != null && (newFloors < 3 || newFloors > 200)) {
            throw new IllegalArgumentException("floors must be between 3 and 200");
        }

        if (newFloorTimeMs != null) {
            floorTimeMs = newFloorTimeMs;
        }
        if (newDoorTimeMs != null) {
            doorTimeMs = newDoorTimeMs;
        }
        if (newCapacity != null) {
            capacity = newCapacity;
        }
        if (newFloors != null) {
            floors = newFloors;
        }
    }

    // Floors are numbered from 0 (ground floor) to floors - 1.
    public synchronized boolean hasFloor(int floor) {
        return floor >= 0 && floor < floors;
    }

    // Getters
    public synchronized int getFloorTimeMs() {
        return floorTimeMs;
    }

    public synchronized int getDoorTimeMs() {
        return doorTimeMs;
    }

    public synchronized int getCapacity() {
        return capacity;
    }

    public synchronized int getFloors() {
        return floors;
    }
}


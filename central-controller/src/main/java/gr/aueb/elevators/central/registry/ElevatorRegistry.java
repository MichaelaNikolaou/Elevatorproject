package gr.aueb.elevators.central.registry;

import gr.aueb.elevators.central.model.ElevatorStatus;

public class ElevatorRegistry {

    // After 3 seconds without a report, an elevator is out of service.
    public static final long TIMEOUT_MS = 3000;

    // Elevators are A to T, so there are at most 20.
    private static final int MAX_ELEVATORS = 20;

    // Box 0 is for elevator A, box 1 for B, and so on.
    // An empty box (null) means the elevator never reported.
    private final ElevatorStatus[] statuses = new ElevatorStatus[MAX_ELEVATORS];

    // The time when each elevator last reported.
    private final long[] lastSeen = new long[MAX_ELEVATORS];

    // Saves the status of an elevator and the current time.
    public void update(ElevatorStatus status) {
        int slot = slotOf(status.getId());
        statuses[slot] = status;
        lastSeen[slot] = System.currentTimeMillis();
    }

    // Is the elevator alive? Yes if it reported in the last 3 seconds.
    public boolean isAlive(String id) {
        int slot = slotOf(id);
        if (statuses[slot] == null) {
            return false;
        }
        long silence = System.currentTimeMillis() - lastSeen[slot];
        return silence <= TIMEOUT_MS;
    }

    // Returns all the elevators we know.
    public ElevatorStatus[] getAll() {
        int count = 0;
        for (ElevatorStatus status : statuses) {
            if (status != null) {
                count++;
            }
        }
        ElevatorStatus[] result = new ElevatorStatus[count];
        int next = 0;
        for (ElevatorStatus status : statuses) {
            if (status != null) {
                result[next] = status;
                next++;
            }
        }
        return result;
    }

    // Returns only the elevators that are alive.
    public ElevatorStatus[] getAlive() {
        int count = 0;
        for (ElevatorStatus status : statuses) {
            if (status != null && isAlive(status.getId())) {
                count++;
            }
        }
        ElevatorStatus[] result = new ElevatorStatus[count];
        int next = 0;
        for (ElevatorStatus status : statuses) {
            if (status != null && isAlive(status.getId())) {
                result[next] = status;
                next++;
            }
        }
        return result;
    }

    // Turns the letter "A" to "T" into a box number from 0 to 19.
    private int slotOf(String id) {
        if (id == null || id.length() != 1) {
            throw new IllegalArgumentException("Elevator id must be a letter from A to T");
        }
        int slot = id.charAt(0) - 'A';
        if (slot < 0 || slot >= MAX_ELEVATORS) {
            throw new IllegalArgumentException("Elevator id must be a letter from A to T");
        }
        return slot;
    }
}

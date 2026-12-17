package gr.aueb.elevators.elevator.logic;

// One passenger that the central controller gave to this elevator.
public class Passenger {

    private final int requestId;     // given by the central controller
    private final int from;          // floor where the passenger waits
    private final int to;            // floor where the passenger wants to go
    private boolean pickedUp = false; // false = still waiting, true = inside the elevator

    public Passenger(int requestId, int from, int to) {
        this.requestId = requestId;
        this.from = from;
        this.to = to;
    }

    // The floor where the elevator must stop for this passenger:
    // first the floor where the passenger waits, then the destination.
    public int getTargetFloor() {
        if (pickedUp) {
            return to;
        }
        return from;
    }

    // Getters
    public int getRequestId() {
        return requestId;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public void setPickedUp(boolean pickedUp) {
        this.pickedUp = pickedUp;
    }
}


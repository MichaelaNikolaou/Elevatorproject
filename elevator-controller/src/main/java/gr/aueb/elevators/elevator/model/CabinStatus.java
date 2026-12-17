package gr.aueb.elevators.elevator.model;

// A snapshot of the elevator at one moment. This is what we send to the central controller.
public class CabinStatus {

    private final String id;               // elevator's letter, e.g. "C"
    private final String url;              // where the elevator listens, e.g. http://localhost:9003
    private final int floor;               // floor it is right now
    private final MoveDirection direction;     // UP, DOWN or IDLE
    private final CabinState state;     // IDLE, MOVING, DOORS_OPEN...
    private final int load;                // people inside right now
    private final int capacity;            // maximum number of people
    private final int activeRequests;      // passengers waiting or travelling
    private final int nextStop;            // next stop (-1 if there is none)

    public CabinStatus(String id, String url, int floor, MoveDirection direction,
                          CabinState state, int load, int capacity,
                          int activeRequests, int nextStop) {
        this.id = id;
        this.url = url;
        this.floor = floor;
        this.direction = direction;
        this.state = state;
        this.load = load;
        this.capacity = capacity;
        this.activeRequests = activeRequests;
        this.nextStop = nextStop;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getUrl() {
        return url;
    }

    public int getFloor() {
        return floor;
    }

    public MoveDirection getDirection() {
        return direction;
    }

    public CabinState getState() {
        return state;
    }

    public int getLoad() {
        return load;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getActiveRequests() {
        return activeRequests;
    }

    public int getNextStop() {
        return nextStop;
    }

    @Override
    public String toString() {
        return "Elevator " + id
                + " floor " + floor
                + " direction " + direction
                + " state " + state
                + " load " + load + "/" + capacity
                + " requests " + activeRequests
                + " next stop " + nextStop;
    }
}


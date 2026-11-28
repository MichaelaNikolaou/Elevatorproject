package gr.aueb.elevators.central.model;
/**
 * A passenger's request: go from one floor to another.
 * It has no request id, because only the central controller gives ids.
 */
public record TripRequest(int from, int to) {

    public TripRequest {
        // A floor can not be negative (the lowest floor is 0).
        if (from < 0 || to < 0) {
            throw new IllegalArgumentException("Floor must not be negative");
        }
        // The passenger must want to go to a different floor.
        if (from == to) {
            throw new IllegalArgumentException("Origin and destination must differ");
        }
    }
}



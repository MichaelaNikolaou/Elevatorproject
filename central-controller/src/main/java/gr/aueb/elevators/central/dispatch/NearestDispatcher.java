package gr.aueb.elevators.central.dispatch;

import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;

// Chooses the nearest elevator for a trip request.
public class NearestDispatcher {

    // Returns the nearest elevator that is not full, or null if there is none.
    public ElevatorStatus choose(TripRequest trip, ElevatorStatus[] elevators) {
        ElevatorStatus best = null;
        int bestDistance = 0;

        for (int i = 0; i < elevators.length; i++) {
            ElevatorStatus elevator = elevators[i];

            // Only elevators that are not full can take the passenger.
            if (elevator.getLoad() < elevator.getCapacity()) {

                // Distance between the elevator and the floor of the passenger.
                int distance = Math.abs(elevator.getFloor() - trip.from());

                // Keep this elevator if it is the first one or if it is closer.
                if (best == null || distance < bestDistance) {
                    best = elevator;
                    bestDistance = distance;
                }
            }
        }

        return best;
    }
}

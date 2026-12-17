package gr.aueb.elevators.elevator.logic;

import gr.aueb.elevators.elevator.model.MoveDirection;
import java.util.List;

// Chooses the next floor where the elevator must stop.
// Rule: keep going in the same direction while there are stops ahead, otherwise take the nearest stop.
public class StopScheduler {

    // Returns the next stop, or -1 if there is no passenger to serve.
    public int nextStop(List<Passenger> passengers, int currentFloor, MoveDirection direction) {

        int bestAhead = -1;     // nearest stop in the current direction
        int bestAny = -1;       // nearest stop in any direction

        for (int i = 0; i < passengers.size(); i++) {
            int target = passengers.get(i).getTargetFloor();

            // Is it the nearest stop so far (in any direction)?
            if (bestAny == -1 || isCloser(target, bestAny, currentFloor)) {
                bestAny = target;
            }

            // Is it the nearest stop so far in the direction we are moving?
            boolean ahead = false;
            if (direction == MoveDirection.UP && target >= currentFloor) {
                ahead = true;
            }
            if (direction == MoveDirection.DOWN && target <= currentFloor) {
                ahead = true;
            }
            if (ahead && (bestAhead == -1 || isCloser(target, bestAhead, currentFloor))) {
                bestAhead = target;
            }
        }

        // Prefer a stop ahead, so the elevator does not change direction without a reason.
        if (bestAhead != -1) {
            return bestAhead;
        }
        return bestAny;
    }

    // True if floor a is closer to the current floor than floor b (a tie goes to the lower floor).
    private boolean isCloser(int a, int b, int currentFloor) {
        int distanceA = Math.abs(a - currentFloor);
        int distanceB = Math.abs(b - currentFloor);
        if (distanceA != distanceB) {
            return distanceA < distanceB;
        }
        return a < b;
    }
}


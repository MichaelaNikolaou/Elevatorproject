package gr.aueb.elevators.elevator.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import gr.aueb.elevators.elevator.model.MoveDirection;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StopSchedulerTest {

    private StopScheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new StopScheduler();
    }

    @Test
    void noPassengersMeansNoStop() {
        int next = scheduler.nextStop(new ArrayList<>(), 4, MoveDirection.IDLE);

        assertEquals(-1, next);
    }

    @Test
    void waitingPassengerMeansStopAtTheFloorWhereHeWaits() {
        List<Passenger> passengers = List.of(new Passenger(1, 3, 5));

        assertEquals(3, scheduler.nextStop(passengers, 0, MoveDirection.IDLE));
    }

    @Test
    void passengerInsideMeansStopAtTheDestination() {
        Passenger passenger = new Passenger(1, 0, 5);
        passenger.setPickedUp(true);

        assertEquals(5, scheduler.nextStop(List.of(passenger), 0, MoveDirection.UP));
    }

    @Test
    void whenIdleTheNearestStopIsChosen() {
        // The elevator is at floor 4. Floor 7 is 3 floors away, floor 2 is 2 floors away.
        List<Passenger> passengers = List.of(new Passenger(1, 7, 9), new Passenger(2, 2, 0));

        assertEquals(2, scheduler.nextStop(passengers, 4, MoveDirection.IDLE));
    }

    @Test
    void whenTwoStopsHaveTheSameDistanceTheLowerFloorWins() {
        // From floor 5, floors 3 and 7 are both 2 floors away.
        List<Passenger> passengers = List.of(new Passenger(1, 7, 9), new Passenger(2, 3, 1));

        assertEquals(3, scheduler.nextStop(passengers, 5, MoveDirection.IDLE));
    }

    @Test
    void goingUpKeepsGoingUpEvenIfAStopBehindIsNearer() {
        // At floor 5 going UP: floor 4 is nearer (1 floor) but it is behind us.
        // Floor 8 is ahead (3 floors), so we continue to floor 8.
        List<Passenger> passengers = List.of(new Passenger(1, 8, 9), new Passenger(2, 4, 6));

        assertEquals(8, scheduler.nextStop(passengers, 5, MoveDirection.UP));
    }

    @Test
    void goingDownKeepsGoingDownEvenIfAStopBehindIsNearer() {
        // At floor 5 going DOWN: floor 6 is nearer (1 floor) but it is behind us.
        // Floor 1 is ahead (4 floors), so we continue to floor 1.
        List<Passenger> passengers = List.of(new Passenger(1, 6, 9), new Passenger(2, 1, 0));

        assertEquals(1, scheduler.nextStop(passengers, 5, MoveDirection.DOWN));
    }

    @Test
    void whenNothingIsAheadTheElevatorTurnsAndTakesTheNearestStop() {
        // Going UP from floor 5, but the only stop is floor 2.
        List<Passenger> passengers = List.of(new Passenger(1, 2, 0));

        assertEquals(2, scheduler.nextStop(passengers, 5, MoveDirection.UP));
    }

    @Test
    void aStopAtTheCurrentFloorIsReturnedSoTheDoorsOpenThere() {
        List<Passenger> passengers = List.of(new Passenger(1, 3, 6));

        assertEquals(3, scheduler.nextStop(passengers, 3, MoveDirection.IDLE));
    }

    @Test
    void waitingAndTravellingPassengersAreMixedCorrectly() {
        Passenger inside = new Passenger(1, 0, 9);
        inside.setPickedUp(true);                     // target: floor 9
        Passenger waiting = new Passenger(2, 4, 2);   // target: floor 4

        // At floor 3 going UP both are ahead, and floor 4 is the nearest.
        assertEquals(4, scheduler.nextStop(List.of(inside, waiting), 3, MoveDirection.UP));
    }
}


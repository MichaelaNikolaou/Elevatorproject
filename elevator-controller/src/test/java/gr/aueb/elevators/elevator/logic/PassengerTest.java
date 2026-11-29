package gr.aueb.elevators.elevator.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PassengerTest {

    @Test
    void gettersReturnTheValuesGivenInTheConstructor() {
        Passenger passenger = new Passenger(7, 2, 9);

        assertEquals(7, passenger.getRequestId());
        assertEquals(2, passenger.getFrom());
        assertEquals(9, passenger.getTo());
    }

    @Test
    void startsAsWaitingAndNotPickedUp() {
        Passenger passenger = new Passenger(1, 0, 5);

        assertFalse(passenger.isPickedUp());
    }

    @Test
    void whileWaitingTheTargetIsTheFloorWhereThePassengerWaits() {
        Passenger passenger = new Passenger(1, 3, 8);

        assertEquals(3, passenger.getTargetFloor());
    }

    @Test
    void afterPickUpTheTargetIsTheDestination() {
        Passenger passenger = new Passenger(1, 3, 8);

        passenger.setPickedUp(true);

        assertTrue(passenger.isPickedUp());
        assertEquals(8, passenger.getTargetFloor());
    }
}

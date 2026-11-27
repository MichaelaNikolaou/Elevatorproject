package gr.aueb.elevators.central.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TripRequestTest {

    @Test
    void keepsFromAndTo() {
        // Create a valid trip request
        TripRequest trip = new TripRequest(0, 5);

        // Check that the values are stored correctly
        assertEquals(0, trip.from());
        assertEquals(5, trip.to());
    }
     @Test
    void rejectsNegativeFloors() {
        // A negative floor is not allowed
        assertThrows(IllegalArgumentException.class, () -> new TripRequest(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new TripRequest(0, -3));
    }

    @Test
    void rejectsSameFromAndTo() {
        // A trip from a floor to the same floor makes no sense
        assertThrows(IllegalArgumentException.class, () -> new TripRequest(4, 4));
    }
}


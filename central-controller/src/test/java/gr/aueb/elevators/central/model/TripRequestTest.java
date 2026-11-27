package gr.aueb.elevators.central.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TripRequestTest {

    @Test
    void keepsFromAndTo() {
        // Create a valid trip request
        TripRequest trip = new TripRequest(0, 5);

        // Check that the values are stored correctly
        assertEquals(0, trip.from());
        assertEquals(5, trip.to());
    }
}


package gr.aueb.elevators.central.dispatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;

// Κλάση ελέγχου (test) για τον NearestDispatcher
public class NearestDispatcherTest {

    // Το αντικείμενο που ελέγχουμε
    private NearestDispatcher dispatcher = new NearestDispatcher();

    // Βοηθητική μέθοδος: φτιάχνει έναν ανελκυστήρα με γράμμα, όροφο, άτομα και χωρητικότητα
    private ElevatorStatus elevator(String id, int floor, int load, int capacity) {
        ElevatorStatus e = new ElevatorStatus(id, "http://localhost", floor, capacity);
        e.setLoad(load);
        return e;
    }

    // Τεστ 1: διαλέγει τον πιο κοντινό ανελκυστήρα
    @Test
    public void choosesNearestElevator() {
        // Ο επιβάτης είναι στον όροφο 4 και θέλει να πάει στον 8
        TripRequest trip = new TripRequest(4, 8);

        // A στον όροφο 9 (απόσταση 5), B στον 6 (απόσταση 2), C στον 0 (απόσταση 4)
        ElevatorStatus[] elevators = {
            elevator("A", 9, 0, 8),
            elevator("B", 6, 0, 8),
            elevator("C", 0, 0, 8)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        // Πρέπει να διαλέξει τον B
        assertEquals("B", chosen.getId());
    }

    // Τεστ 2: η απόσταση μετράει σωστά και για ανελκυστήρα ΚΑΤΩ από τον επιβάτη
    @Test
    public void elevatorBelowPassengerIsMeasuredCorrectly() {
        TripRequest trip = new TripRequest(5, 0);

        // A στον όροφο 2 (3 κάτω), B στον 9 (4 πάνω)
        ElevatorStatus[] elevators = {
            elevator("A", 2, 0, 8),
            elevator("B", 9, 0, 8)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        // Ο A είναι πιο κοντά (3 < 4)
        assertEquals("A", chosen.getId());
    }

    // Τεστ 3: ανελκυστήρας στον ίδιο όροφο με τον επιβάτη επιλέγεται (απόσταση 0)
    @Test
    public void elevatorOnSameFloorIsChosen() {
        TripRequest trip = new TripRequest(3, 7);

        ElevatorStatus[] elevators = {
            elevator("A", 1, 0, 8),
            elevator("B", 3, 0, 8)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        assertEquals("B", chosen.getId());
    }

    // Τεστ 4: ο γεμάτος ανελκυστήρας προσπερνιέται, ακόμα κι αν είναι πιο κοντά
    @Test
    public void skipsFullElevator() {
        TripRequest trip = new TripRequest(4, 8);

        // A στον όροφο 4 αλλά γεμάτος (8/8), B στον 7 με χώρο
        ElevatorStatus[] elevators = {
            elevator("A", 4, 8, 8),
            elevator("B", 7, 2, 8)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        // Πρέπει να διαλέξει τον B
        assertEquals("B", chosen.getId());
    }

    // Τεστ 5: σε ισοπαλία κρατάει τον πρώτο
    @Test
    public void tieKeepsFirstElevator() {
        TripRequest trip = new TripRequest(5, 9);

        // A και B απέχουν και οι δύο 2 ορόφους
        ElevatorStatus[] elevators = {
            elevator("A", 3, 0, 8),
            elevator("B", 7, 0, 8)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        assertEquals("A", chosen.getId());
    }

    // Τεστ 6: αν όλοι είναι γεμάτοι, επιστρέφει null
    @Test
    public void returnsNullWhenAllFull() {
        TripRequest trip = new TripRequest(4, 8);

        ElevatorStatus[] elevators = {
            elevator("A", 4, 8, 8),
            elevator("B", 6, 10, 10)
        };

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        assertNull(chosen);
    }

    // Τεστ 7: αν δεν υπάρχει κανένας ανελκυστήρας, επιστρέφει null
    @Test
    public void returnsNullWhenNoElevators() {
        TripRequest trip = new TripRequest(4, 8);

        // Άδειος πίνακας
        ElevatorStatus[] elevators = {};

        ElevatorStatus chosen = dispatcher.choose(trip, elevators);

        assertNull(chosen);
    }
}
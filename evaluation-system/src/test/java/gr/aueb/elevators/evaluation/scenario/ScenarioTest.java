package gr.aueb.elevators.evaluation.scenario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Τεστ για την κλάση Scenario.
 * Ελέγχουμε τους κανόνες του constructor, ότι ο πίνακας αντιγράφεται
 * (ώστε να μην αλλάζει απ' έξω) και τη μέθοδο fitsIn().
 */
class ScenarioTest {

    /** Βοηθητική μέθοδος: ένας πίνακας με δύο έγκυρους επιβάτες. */
    private PassengerRequest[] twoPassengers() {
        return new PassengerRequest[] {
            new PassengerRequest(1, 0L, 0, 5),
            new PassengerRequest(2, 1000L, 3, 1)
        };
    }

    /** Με έγκυρα δεδομένα το σενάριο δημιουργείται σωστά. */
    @Test
    void validScenario_isCreatedSuccessfully() {
        Scenario s = new Scenario("test", twoPassengers());

        assertEquals("test", s.getName());
        assertEquals(2, s.size());
        assertEquals(1, s.get(0).id());
        assertEquals(2, s.get(1).id());
    }

    /** Σενάριο χωρίς επιβάτες επιτρέπεται και έχει μέγεθος 0. */
    @Test
    void emptyScenario_hasSizeZero() {
        Scenario s = new Scenario("empty", new PassengerRequest[0]);

        assertEquals(0, s.size());
    }

    // ---- Έλεγχοι για το όνομα (κανόνας: null ή blank) ----

    @Test
    void nullName_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Scenario(null, twoPassengers()));

        assertEquals("Το σενάριο πρέπει να έχει όνομα", ex.getMessage());
    }

    @Test
    void blankName_throwsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Scenario("   ", twoPassengers()));
    }

    @Test
    void emptyName_throwsException() {
        assertThrows(IllegalArgumentException.class,
            () -> new Scenario("", twoPassengers()));
    }

    // ---- Έλεγχος για τον πίνακα ----

    @Test
    void nullRequests_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Scenario("test", null));

        assertEquals("Ο πίνακας επιβατών δεν μπορεί να είναι null", ex.getMessage());
    }

    // ---- Αντίγραφα του πίνακα ----

    /** Αν αλλάξει ο αρχικός πίνακας μετά τη δημιουργία, το σενάριο δεν πρέπει να επηρεαστεί. */
    @Test
    void changingOriginalArray_doesNotAffectScenario() {
        PassengerRequest[] original = twoPassengers();
        Scenario s = new Scenario("test", original);

        original[0] = new PassengerRequest(99, 0L, 1, 2);

        assertEquals(1, s.get(0).id());
    }

    /** Το getRequests() επιστρέφει αντίγραφο: αλλαγές σε αυτό δεν περνάνε στο σενάριο. */
    @Test
    void changingReturnedArray_doesNotAffectScenario() {
        Scenario s = new Scenario("test", twoPassengers());

        PassengerRequest[] copy = s.getRequests();
        copy[0] = new PassengerRequest(99, 0L, 1, 2);

        assertEquals(1, s.get(0).id());
        assertNotSame(copy, s.getRequests());
    }

    // ---- fitsIn ----

    /** Όλοι οι επιβάτες είναι στους ορόφους 0-5, άρα χωράνε σε κτίριο 6 ορόφων. */
    @Test
    void allPassengersInside_fits() {
        Scenario s = new Scenario("test", twoPassengers());

        assertTrue(s.fitsIn(6));
    }

    /** Αρκεί ένας επιβάτης εκτός κτιρίου (όροφος 5 σε κτίριο 5 ορόφων) για να αποτύχει. */
    @Test
    void onePassengerOutside_doesNotFit() {
        Scenario s = new Scenario("test", twoPassengers());

        assertFalse(s.fitsIn(5));
    }
}

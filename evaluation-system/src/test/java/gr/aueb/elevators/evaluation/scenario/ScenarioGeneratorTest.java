package gr.aueb.elevators.evaluation.scenario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Τεστ για την κλάση ScenarioGenerator.
 * Ελέγχουμε ότι τα σενάρια έχουν σωστό πλήθος επιβατών, έγκυρους ορόφους,
 * είναι ταξινομημένα κατά χρόνο και ότι το ίδιο seed δίνει το ίδιο σενάριο.
 */
class ScenarioGeneratorTest {

    /** Το τυχαίο σενάριο έχει όσους επιβάτες ζητήσαμε, όλους μέσα στο κτίριο. */
    @Test
    void randomScenario_hasCorrectPassengers() {
        Scenario s = new ScenarioGenerator(42).random(50, 10, 60_000);

        assertEquals(50, s.size());
        for (int i = 0; i < s.size(); i++) {
            PassengerRequest r = s.get(i);
            assertNotEquals(r.from(), r.to());
            assertTrue(r.fitsIn(10));
        }
    }

    /** Στο κτίριο με τους λιγότερους ορόφους (3) πρέπει επίσης να δουλεύει. */
    @Test
    void randomScenario_worksWithMinimumFloors() {
        Scenario s = new ScenarioGenerator(1).random(30, 3, 60_000);

        assertTrue(s.fitsIn(3));
    }

    /** Στην πρωινή αιχμή όλοι ξεκινούν από το ισόγειο και κανείς δεν πάει στο ισόγειο. */
    @Test
    void morningPeak_startsFromGroundFloor() {
        Scenario s = new ScenarioGenerator(1).morningPeak(20, 10, 60_000);

        for (int i = 0; i < s.size(); i++) {
            assertEquals(0, s.get(i).from());
            assertTrue(s.get(i).to() >= 1);
            assertTrue(s.get(i).to() <= 9);
        }
    }

    /** Οι χρόνοι είναι μέσα στη διάρκεια του σεναρίου. */
    @Test
    void times_areWithinDuration() {
        Scenario s = new ScenarioGenerator(5).random(40, 10, 60_000);

        for (int i = 0; i < s.size(); i++) {
            assertTrue(s.get(i).timeMs() >= 0);
            assertTrue(s.get(i).timeMs() < 60_000);
        }
    }

    /** Κάθε επιβάτης εμφανίζεται την ίδια στιγμή ή μετά τον προηγούμενο. */
    @Test
    void passengers_areSortedByTime() {
        Scenario s = new ScenarioGenerator(7).random(30, 10, 60_000);

        for (int i = 1; i < s.size(); i++) {
            assertTrue(s.get(i).timeMs() >= s.get(i - 1).timeMs());
        }
    }

    /** Ίδιο seed, ίδιοι επιβάτες: έτσι οι δοκιμές επαναλαμβάνονται. */
    @Test
    void sameSeed_givesSameScenario() {
        Scenario a = new ScenarioGenerator(42).random(10, 10, 60_000);
        Scenario b = new ScenarioGenerator(42).random(10, 10, 60_000);

        for (int i = 0; i < a.size(); i++) {
            assertEquals(a.get(i), b.get(i));
        }
    }
}

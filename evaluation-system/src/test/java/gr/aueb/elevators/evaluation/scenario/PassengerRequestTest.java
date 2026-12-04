package gr.aueb.elevators.evaluation.scenario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Τεστ για την κλάση PassengerRequest.
 * Ελέγχουμε κάθε κανόνα του constructor ξεχωριστά,
 * με έμφαση στις οριακές τιμές, και τη μέθοδο fitsIn().
 */
class PassengerRequestTest {

    /** Με έγκυρα δεδομένα το αντικείμενο δημιουργείται και τα πεδία επιστρέφουν ό,τι δόθηκε. */
    @Test
    void validRequest_isCreatedSuccessfully() {
        PassengerRequest r = new PassengerRequest(1, 3500L, 2, 7);

        assertEquals(1, r.id());
        assertEquals(3500L, r.timeMs());
        assertEquals(2, r.from());
        assertEquals(7, r.to());
    }

    // ---- Οριακές τιμές για τους ορόφους (κανόνας: όροφος < 0) ----

    /** Όριο 0: το ισόγειο πρέπει να γίνεται δεκτό και ως αφετηρία και ως προορισμός. */
    @Test
    void groundFloor_isAllowed() {
        assertDoesNotThrow(() -> new PassengerRequest(1, 0L, 0, 5));
        assertDoesNotThrow(() -> new PassengerRequest(2, 0L, 5, 0));
    }

    /** Όριο -1 στην αφετηρία: η πρώτη μη έγκυρη τιμή. */
    @Test
    void negativeFrom_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new PassengerRequest(1, 0L, -1, 5));

        assertEquals("Ο όροφος δεν μπορεί να είναι αρνητικός", ex.getMessage());
    }

    /** Όριο -1 στον προορισμό: ελέγχουμε και τη δεύτερη πλευρά του ||. */
    @Test
    void negativeTo_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new PassengerRequest(1, 0L, 5, -1));

        assertEquals("Ο όροφος δεν μπορεί να είναι αρνητικός", ex.getMessage());
    }

    // ---- Αφετηρία και προορισμός (κανόνας: from == to) ----

    /** Ίδιος όροφος αφετηρίας και προορισμού δεν επιτρέπεται. */
    @Test
    void sameFromAndTo_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new PassengerRequest(1, 0L, 4, 4));

        assertEquals("Αφετηρία και προορισμός πρέπει να διαφέρουν", ex.getMessage());
    }

    /** Γειτονικοί όροφοι (διαφορά 1) πρέπει να γίνονται δεκτοί. */
    @Test
    void adjacentFloors_areAllowed() {
        assertDoesNotThrow(() -> new PassengerRequest(1, 0L, 4, 5));
    }

    // ---- Οριακές τιμές για τον χρόνο (κανόνας: timeMs < 0) ----

    /** Όριο 0: ο επιβάτης εμφανίζεται στην αρχή του σεναρίου. */
    @Test
    void zeroTime_isAllowed() {
        PassengerRequest r = new PassengerRequest(1, 0L, 0, 3);

        assertEquals(0L, r.timeMs());
    }

    /** Όριο -1: η πρώτη μη έγκυρη τιμή χρόνου. */
    @Test
    void negativeTime_throwsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new PassengerRequest(1, -1L, 0, 3));

        assertEquals("Ο χρόνος δεν μπορεί να είναι αρνητικός", ex.getMessage());
    }

    // ---- fitsIn: όροφοι από 0 έως floors - 1 ----

    /** Ο τελευταίος όροφος (floors - 1) χωράει στο κτίριο. */
    @Test
    void lastFloor_fitsInBuilding() {
        PassengerRequest r = new PassengerRequest(1, 0L, 0, 9);

        assertTrue(r.fitsIn(10));
    }

    /** Όροφος ίσος με floors είναι ήδη εκτός κτιρίου. Πιάνει το λάθος <= αντί για <. */
    @Test
    void floorEqualToFloors_doesNotFit() {
        PassengerRequest r = new PassengerRequest(1, 0L, 0, 10);

        assertFalse(r.fitsIn(10));
    }

    /** Ελέγχουμε και την αφετηρία, όχι μόνο τον προορισμό. */
    @Test
    void fromOutsideBuilding_doesNotFit() {
        PassengerRequest r = new PassengerRequest(1, 0L, 15, 2);

        assertFalse(r.fitsIn(10));
    }

    // ---- Ισότητα ----

    /** Δύο αιτήματα με τα ίδια πεδία πρέπει να είναι ίσα και να έχουν ίδιο hashCode. */
    @Test
    void equalRequests_areEqual() {
        PassengerRequest r1 = new PassengerRequest(1, 500L, 2, 6);
        PassengerRequest r2 = new PassengerRequest(1, 500L, 2, 6);

        assertEquals(r1, r2);
        assertEquals(r1.hashCode(), r2.hashCode());
    }
}

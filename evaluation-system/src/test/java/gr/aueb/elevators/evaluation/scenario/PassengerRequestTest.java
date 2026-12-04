package gr.aueb.elevators.evaluation.scenario;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Τεστ για την κλάση PassengerRequest.
 * Ελέγχουμε κάθε κανόνα του constructor ξεχωριστά,
 * με έμφαση στις οριακές τιμές, και τη μέθοδο fitsIn().
 */
class PassengerRequestTest {
    @Test
    void validRequest() {
        PassengerRequest r = new PassengerRequest(1, 3500L, 2, 7);

        assertEquals(1, r.id());
        assertEquals(3500L, r.timeMs());
        assertEquals(2, r.from());
        assertEquals(7, r.to());
    }

    /** ¨Οριο 0: το ισόγειο πρέπει να γίνεται δεκτό και ως αφετηρία και ως προορισμός */
    @Test
    void groundFloorisAllowed() {
       PassengerRequest up = new PassengerRequest(1, 0, 0, 5);
       PassengerRequest down = new PassengerRequest(2, 0, 5, 0);

       assertEquals(0, up.from());
       assertEquals(0, down.to());
    }
    
    /**Αρνητική αφετηρία δεν επιτρέπεται */
    @Test
    void negativeForm() {
        try {
            new PassengerRequest(1, 0, -1, 5);
            fail("Έπρεπε να πετάξει σφάλμα");
        } catch (IllegalArgumentException e) {
            //σωστό
        }
    }

    /**Άρνητικός προορισμός δεν επιτρέπεται */
    @Test
    void negativeTo() {
       try {
            new PassengerRequest(1, 0, 5, -1);
            fail("Έπρεπε να πετάξει σφάλμα");
        } catch (IllegalArgumentException e) {
            //σωστό
        } 
    }
    /** Ίδιος όροφος αφετηρίας και προορισμού δεν επιτρέπεται */
    @Test
    void sameFromAndTo() {
        try {
            new PassengerRequest(1, 0, 4, 4);
            fail("Έπρεπε να πετάξει σφάλμα");
        } catch (IllegalArgumentException e) {
            //σωστό
        } 
    }

    /**Άρνητικός χρόνος δεν επιτρέπεται */
    @Test
    void negativeTime() {
        try {
            new PassengerRequest(1, -1, 0, 3);
            fail("Έπρεπε να πετάξει σφάλμα");
        } catch (IllegalArgumentException e) {
            //σωστό
        } 
    }

    /**Ο τελευταίος όροφος (δηλαδή ο 9ος) χωράει */
    @Test
    void lastFloorFits() {
        PassengerRequest r = new PassengerRequest(1,0,0,9);
        assertTrue(r.fitsIn(10));
    }

    /**O όροφος 10 σε κτίριο 10 ορόφων δεν χωράει */
    @Test
    void floorTenDoesNotFit() {
        PassengerRequest r = new PassengerRequest(1, 0, 0, 10);
        assertFalse(r.fitsIn(10));
    }
}

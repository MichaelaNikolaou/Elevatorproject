package gr.aueb.elevators.evaluation.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Οι χρόνοι είναι σε ms και το -1 σημαίνει "δεν έχει συμβεί ακόμα"
 */


class TripTest {
    private Trip trip;

    @BeforeEach 
    void setUp() {
        trip = new Trip(1, 0, 5, 1000);
    }

    // ---- constructor ----

    /** Ο constructor αποθηκεύει σωστά τα παιδιά που δίνονται. */

    @Test 
    void constructorSetsFinalFields() {
        assertEquals(1, trip.getId());
        assertEquals(0, trip.getFrom());
        assertEquals(5, trip.getTo());
        assertEquals(1000, trip.getRequestTime());
    }

    /** Αρχικά δεν υπάρχει ανελκυστήρας και οι χρόνοι pickup/arrival είναι -1 */
    @Test 
    void initialStateIsUnassignedAndNotStarted() {
        assertNull(trip.getElevator());
        assertEquals(-1, trip.getPickupTime());
        assertEquals(-1, trip.getArrivalTime());
    }

    /** μία νέα διαδρομή περιμένει και δεν έχει ολοκληρωθεί. */
    @Test 
    void newTripWaitingAndNotCompleted() {
        assertTrue(trip.isWaiting());
        assertFalse(trip.isCompleted());
    }

    // ---- αλλαγές κατάστασης----
    
    /** Το assign() αποθηκεύει τον ανελκυστήρα που ανατέθηκε.  */
    @Test 
    void assignSetsElevator() {
        trip.assign("A");
        assertEquals("A", trip.getElevator());
    }

    /** Το pickedUp() καταγράφει πότε μπήκε ο επιβάτης. */
    @Test 
    void pickedUpSetsPickUpTime() {
        trip.pickedUp(3000);
        assertEquals(3000, trip.getPickupTime());
    }

    /** To arrived() καταγράφει πότε έφτασε ο επιβάτης στον προορισμό. */
    @Test 
    void arrivedSetsArrivalTime() {
        trip.arrived(8000);
        assertEquals(8000, trip.getArrivalTime());
    }

    // ---- ερωτήσεις ----
    

    /** Μετά το pickup ο επιβάτης δεν περιμένει πια. */
    @Test 
    void isWaitingBecomesFalseAfterPickup() {
        trip.pickedUp(3000);
        assertFalse(trip.isWaiting());
    }

    /** μετά την άφιξη η διαδρομή θεωρείται ολοκληρωμένη. */
    @Test 
    void isCompletedBecomesTrueAfterArrival() {
        trip.pickedUp(3000);
        trip.arrived(8000);
        assertTrue(trip.isCompleted());
    }

    // ---- waitTime ----

    /** χωρίς pickup ο χρόνος αναμονής είναι -1 */
    @Test 
    void waitTimeIsMinusOneBeforePickup() {
        assertEquals(-1, trip.waitTime());
    }

    /** αναμονή = pickupTime - requestTime (3500 - 1000) */
    @Test 
    void waitTimeIsPickupMinusRequest() {
        trip.pickedUp(3500);
        assertEquals(2500, trip.waitTime());
    }

    /** οριακή περίπτωση: ο ανελκυστήρας ήταν ήδη εκεί, αναμονή 0 */
    @Test 
    void waitTimeIsZeroWhenPickedUpAtRequestTime() {
        trip.pickedUp(1000);
        assertEquals(0, trip.waitTime());
    }

    // ---- travelTime ----

    /** Χωρίς pickup, ο χρόνος διαδρομής είναι -1 */
    @Test 
    void travelTimeIsMinusOneBeforePickup() {
        assertEquals(-1, trip.travelTime());
    }
    
    /** με pickup χωρίς άφιξη, ο χρόνος διαδρομής είναι -1 */
    @Test 
    void travelTimeIsMinusOneBeforeArrival() {
        trip.pickedUp(3000);
        assertEquals(-1, trip.travelTime());
    }

    /** Διαδρομή = arrivalTime - pickupTime(8000 - 3000). */
    @Test 
    void travelTimeIsArrivalMinusPickup() {
        trip.pickedUp(3000);
        trip.arrived(8000);
        assertEquals(5000, trip.travelTime());
    }

    // ---- totalTime ----
    /** χωρίς άφιξη, ο συνολικός χρόνος είναι -1(ακόμα κι αν έγινε pickup) */
    @Test 
    void totalTimeIsMinusOneBeforeArrival() {
        assertEquals(-1, trip.totalTime());
        trip.pickedUp(3000);
        assertEquals(-1, trip.totalTime());
    }

    /** σύνολο = arrivalTime - requestTime(8000 -1000) */
    @Test 
    void totalTimeIsArrivalMinusRequest() {
        trip.pickedUp(3000);
        trip.arrived(8000);
        assertEquals(7000, trip.totalTime());
    }

    /** συνέπεια: συνολικός χρόνος = αναμονή + διαδρομή */
    @Test void totalTimeEqualsWaitPlusTravel() {
        trip.pickedUp(3000);
        trip.arrived(8000);
        assertEquals(trip.waitTime() + trip.travelTime(), trip.totalTime());
    }

    // ---- toString ----

    /** ολοκληρωμένη διαδρομή: εμφανίζει ανελκυστήρα, αναμονή και διαδρομή */
    @Test
    void toStringContainsTripInfo() {
        trip.assign("A");
        trip.pickedUp(3000);
        trip.arrived(8000);

        String text = trip.toString();
        
        assertTrue(text.contains("Trip 1"));
        assertTrue(text.contains("A"));
        assertTrue(text.contains("2000"));
        assertTrue(text.contains("5000"));
    }

    /** νέα διαδρομή: ανελκυστήρας null και χρόνοι -1 */
    @Test 
    void toStringOfNewTripShowsUnassignedAndMinusOne() {
        String text = trip.toString();

        assertTrue(text.contains("null"));
        assertTrue(text.contains("-1"));
    }

    // ---- μη έγκυρες μεταβάσεις και όρια ----
    //σημείωση: η κλάση Trip δεν επικυρώνει τις μεταβάσεις, δηλαδή δέχεται
    //οποιονδήποτε χρόνο. Τα τεστ τεκμηριώνουν αυτή την τωρινή συμπεριφορά.

    /** Το arrived() πριν το pickedUp(): η άφιξη καταγράφεται, η διαδρομή όμως δεν υπολογίζεται. */
    @Test
    void arrivedBeforePickedUpLeavesTravelTimeUnknown() {
        trip.arrived(8000);

        assertEquals(8000, trip.getArrivalTime());
        assertEquals(-1, trip.travelTime());
        assertTrue(trip.isCompleted());
    }

    /** άφιξη πριν το pickup (χρονικά): ο χρόνος διαδρομής βγαίνει αρνητικός. */
    @Test
    void arrivalTimeBeforePickupTimeGivesNegativeTravelTime() {
        trip.pickedUp(5000);
        trip.arrived(4000);

        assertEquals(-1000, trip.travelTime());
    }

    /** Pickup πριν το αίτημα (χρονικά): ο χρόνος αναμονής βγαίνει αρνητικός. */
    @Test
    void pickupBeforeRequestTimeGivesNegativeWaitTime() {
        trip.pickedUp(500);

        assertEquals(-500, trip.waitTime());
    }

    /** Όριο: άφιξη την ίδια στιγμή με το pickup δίνει διαδρομή 0. */
    @Test
    void travelTimeIsZeroWhenArrivedAtPickupTime() {
        trip.pickedUp(3000);
        trip.arrived(3000);

        assertEquals(0, trip.travelTime());
    }

    /** Όριο: άφιξη την ίδια στιγμή με το αίτημα δίνει συνολικό χρόνο 0. */
    @Test
    void totalTimeIsZeroWhenArrivedAtRequestTime() {
        trip.arrived(1000);

        assertEquals(0, trip.totalTime());
    }
}

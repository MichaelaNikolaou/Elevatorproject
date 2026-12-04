package gr.aueb.elevators.evaluation.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


 class EventCollectorTest {
    
    private EventCollector collector;

    // Πριν από κάθε τεστ φτιάχνουμε νέο collector με χωρητικότητα 3
    @BeforeEach 
    void setUp() {
        collector = new EventCollector(3);
    }

    // βοηθητική μέθοδος: δημιουργεί ένα έγκυρο γεγονός
    // ( το record ελέγχει ότι elevator != κενό, type != null, floor >= 0)
    private ElevatorEvent createEvent() {
        return new ElevatorEvent("E1", EventType.values()[0], 0, 1000L);
    }

    // --- getCount / receive ---

    @Test 
    void newCollectorIsEmpty() {
        assertEquals(0, collector.getCount());
    }

    @Test 
    void receiveIncreasesCount() {
        collector.receive(createEvent());
        assertEquals(1, collector.getCount());

        collector.receive(createEvent());
        assertEquals(2, collector.getCount());
    }

    // Τα γεγονότα πρέπει να αποθηκεύονται με τη σειρά άφιξης
    @Test 
    void receiveStoresEventsInOrder() {
        ElevatorEvent first = createEvent();
        ElevatorEvent second = createEvent();

        collector.receive(first);
        collector.receive(second);

        assertSame(first, collector.get(0));
        assertSame(second, collector.get(1));
    }

    // Ο πίνακας μπορεί να γεμίσει ακριβώς μέχρι τη χωρητικότητά του
    @Test 
    void receiveCanFillCollectorToCapacity() {
        collector.receive(createEvent());
        collector.receive(createEvent());
        collector.receive(createEvent());

        assertEquals(3, collector.getCount());
    }

    // Όταν είναι γεμάτος, το επόμενο receive πατάει exception
    //  και το count δεν αλλάζει
    @Test 
    void receiveThrowsWhenCollectorIsFull() {
        collector.receive(createEvent());
        collector.receive(createEvent());
        collector.receive(createEvent());

        assertThrows(IllegalStateException.class,
             () -> collector.receive(createEvent()));
        assertEquals(3 , collector.getCount());     
    }

    // Οριακή περίπτωση: χωρητικότητα 0
    @Test 
    void zeroCapacityCollectorRejectsAnyEvent() {
        EventCollector empty = new EventCollector(0);

        assertThrows(IllegalStateException.class,
            () -> empty.receive(createEvent()));
    }

    // --- get ---
    
    @Test 
    void getThrowsForNegativeIndex() {
        collector.receive(createEvent());

        assertThrows(IndexOutOfBoundsException.class, () -> collector.get(-1));
    }

    // Έγκυροι Δείκτες: 0 έως count-1, άραο δείκτης count δεν ειναι έγκυρος
    @Test 
    void getThrowsWhenIndexEqualsCount() {
        collector.receive(createEvent());

        assertThrows(IndexOutOfBoundsException.class, () -> collector.get(1));
    }

    @Test 
    void getThrowsOnEmptyCollector() {
        assertThrows(IndexOutOfBoundsException.class, () -> collector.get(0));
        }

        //Θέση μέσα στον πίνακα αλλά πέρα από το count δεν παύει να επιστρέφει null
        @Test 
        void getDoesNotExposeUnfilledSlotWithinCapacity() {
            collector.receive(createEvent());

            assertThrows(IndexOutOfBoundsException.class, () -> collector.get(2));
        }

        // --- constructor ---

        @Test 
        void negativeCapacityThrows() {
            assertThrows(NegativeArraySizeException.class,
                 () -> new EventCollector(-1));
        }

}

package gr.aueb.elevators.evaluation.model;

/**
 * Μαζεύει τα γεγονότα των ανελκυστήρων.
 * Προς το παρόν τα γεγονότα έρχονται με κλήση της receive().
 * Αργότερα ο HTTP server θα καλεί την ίδια μέθοδο.
 */
public class EventCollector {

    private final ElevatorEvent[] events; 
    private int count = 0;

    public EventCollector(int maxEvents) {
        this.events = new ElevatorEvent[maxEvents];
    }

    /** Δέχεται ένα γεγονός και το αποθηκεύει. */
    public synchronized void receive(ElevatorEvent event) {
        if (count == events.length) {
            throw new IllegalStateException("Γέμισε ο πίνακας γεγονότων");
        }
        events[count] = event;
        count++;
        System.out.println("Γεγονός #" + count +": ανελκυστήρας " + event.elevator() + " " + event.type() + " στον όροφο " + event.floor());
    }

    /** Πόσα γεγονότα έχουμε δεχτεί. */
    public synchronized int getCount() {
        return count;
    }

    /** το γεγονός στη θέση i (από 0 έως getCount()-1). */
    public synchronized ElevatorEvent get(int i) {
        if (i < 0 || i >= count) {
            throw new IndexOutOfBoundsException("Δεν υπάρχει γεγονός στη θέση " + i);
        }
        return events[i];
    }
}

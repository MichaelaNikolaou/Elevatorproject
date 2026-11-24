package gr.aueb.elevators.evaluation.scenario;
import java.util.List;
/**
 * Ένα σενάριο λειτουργίας: όνομα και λίστα επιβατών, τακινομημένη κατά τον χρόνο που εμφανίζεται ο καθένας
 */
public record Scenario(String name,List<PassengerRequest> requests) {
    public Scenario {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Το σενάριο πρέπει να έχει όνομα");
        }
        requests = List.copyOf(requests);
    }
    public int size() {
        return requests.size();
    }
    public boolean fitsIn(int floors) {
        for (PassengerRequest r: requests) {
            if (!r.fitsIn(floors)) {
                return false;
            }
        }
        return true;
    }
}

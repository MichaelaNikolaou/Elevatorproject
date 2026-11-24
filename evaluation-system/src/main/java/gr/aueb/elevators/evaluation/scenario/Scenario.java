package gr.aueb.elevators.evaluation.scenario;
import java.util.List;
/**
 * Ένα σενάριο λειτουργίας: όνομα και πίνακας επιβατών, ταξινομημένος κατά τον χρόνο που εμφανίζεται ο καθένας
 */
public class Scenario {
    
    public final String name;
    public final PassengerRequest[] requests;

    public Scenario(String name, PassengerRequest[] requests) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Το σενάριο πρέπει να έχει όνομα");
        }
        if (requests == null) {
            throw new IllegalArgumentException("Ο πίνακας επιβατών δεν μπορεί να είναι null");
        }
        this.name = name;
        this.requests = requests.clone();
    }
    
    public String getName() {
        return name;
    }
    public PassengerRequest[] getRequests() {
        return requests.clone();
    }
    /**Πόσοι επιβάτεσ υπάρχουν στο σενάριο */
    public int size() {
        return requests.length;
    }
    public PassengerRequest get(int i) {
        return requests[i];
    }
    public boolean fitsIn(int floors) {
        for (int i = 0; i < requests.length; i++) {
            if (!requests[i].fitsIn(floors)) {
                return false;
            }
        }
        return true;
    }
    @Override
    public String toString() {
        return "Scenario" + name + "με" + requests.length +"επιβάτες";
    }
}
          
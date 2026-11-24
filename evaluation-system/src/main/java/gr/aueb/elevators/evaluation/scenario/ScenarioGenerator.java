package gr.aueb.elevators.evaluation.scenario;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;

public class ScenarioGenerator {
    private final Random random;

    /**
     * Φτιάχχνει τη γεννήτρια σεναρίων
     * Το seed είναι ο αριθμός από τον οποίο ξεκινούν οι τυχαίοι αριθμοί
     * Με το ίδιο(σταθερό) seed βγαίνουν πάντα οι ίδιοι επιβάτες ώστε να μπορούμε να επαναλάβουμε μια δοκιμή και να συγκρίνουμε τα αποτελέσματα
     */
    public ScenarioGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**Μια τυχαία κίνηση: από οποιονδήποτε όροφο σε κάποιον άλλον τυχαίο όροφο */
    public Scenario random(int passengers, int floors, long durationMs) {
        PassengerRequest[] requests = new PassengerRequest[passengers];
        for (int i = 0; i < passengers; i++) {
            int from = random.nextInt(floors);
            int to = randomOtherFloor(from, floors);
            requests[i] = new PassengerRequest(i + 1, randomTime(durationMs), from, to);
        }
        return build("random", requests);
    }

    /**Πρωινή αιχμή: όλοι ξεκινούν απο το ισόγειο(0) και πάνε προσ τα πάνω */
    public Scenario morningPeak(int passengers, int floors, long durationMs) {
        PassengerRequest[] requests = new PassengerRequest[passengers];
        for(int i = 0; i < passengers; i++) {
            int to = 1 +random.nextInt(floors - 1);
            requests[i] = new PassengerRequest(i + 1, randomTime(durationMs), 0, to);
        }
        return build("morning-peak", requests);
    }
    
    //Βοηθητικοί μέθοδοι

    /**Διαλέγει τυχαίο όροφο πέρα απο τον from */
    private int randomOtherFloor(int from, int floors) {
        int to;
        do {
            to = random.nextInt(floors);
        } while (to == from);
        return to;
    }

    /**Τυχαία στιγμή από 0 εώς durationMs. */
    private long randomTime(long durationMs) {
        return (long) (random.nextDouble() * durationMs);
    }

    /**Ταξινομεί τους επιβάτες κατά χρόνο και φτιάχνει το σενάριο */
    private Scenario build(String name, PassengerRequest[] requests) {
        Arrays.sort(requests, Comparator.comparingLong(PassengerRequest::timeMs));
        return new Scenario(name, requests);
    }
}

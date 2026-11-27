package gr.aueb.elevators.central.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.registry.ElevatorRegistry;

// Κλάση test για την CentralService
public class CentralServiceTest {

    // Κτίριο με 4 ανελκυστήρες και 10 ορόφους (0 έως 9)
    private Config config = new Config(4, 10, "nearest");

    // Άδειο registry: στην αρχή δεν έχει αναφερθεί κανένας ανελκυστήρας
    private ElevatorRegistry registry = new ElevatorRegistry();

    // Το αντικείμενο που ελέγχουμε
    private CentralService service = new CentralService(registry, config);

    // Βοηθητική μέθοδος: φτιάχνει έναν ανελκυστήρα με γράμμα, όροφο, άτομα και χωρητικότητα
    private ElevatorStatus elevator(String id, int floor, int load, int capacity) {
        ElevatorStatus e = new ElevatorStatus(id, "http://localhost", floor, capacity);
        e.setLoad(load);
        return e;
    }

    // Τεστ 1: τα αιτήματα παίρνουν αριθμούς 1, 2, 3 με τη σειρά
    @Test
    public void requestIdsStartFromOneAndIncrease() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));
        assertEquals(2, service.submitRequest(new TripRequest(3, 1)));
        assertEquals(3, service.submitRequest(new TripRequest(9, 0)));
    }

    // Τεστ 2: όροφος που δεν υπάρχει στο κτίριο δίνει εξαίρεση
    @Test
    public void submitRequestRejectsFloorOutsideBuilding() {
        // Το κτίριο έχει ορόφους 0 έως 9, άρα ο 10 δεν υπάρχει
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(2, 10)));
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(15, 3)));
    }

    // Τεστ 3: αν δεν υπάρχει αίτημα (null), δίνει εξαίρεση
    @Test
    public void submitRequestRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(null));
    }

    // Τεστ 4: ένα λάθος αίτημα δεν "τρώει" αριθμό
    @Test
    public void wrongRequestDoesNotUseAnId() {
        assertEquals(1, service.submitRequest(new TripRequest(0, 5)));

        // Λάθος αίτημα: δεν πρέπει να πάρει τον αριθμό 2
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, 50)));

        // Το επόμενο σωστό αίτημα παίρνει το 2
        assertEquals(2, service.submitRequest(new TripRequest(1, 4)));
    }

    // Τεστ 5: διαλέγει τον πιο κοντινό ανελκυστήρα
    @Test
    public void chooseElevatorReturnsNearest() {
        // A στον όροφο 9, B στον 3, C στον 0
        service.reportStatus(elevator("A", 9, 0, 8));
        service.reportStatus(elevator("B", 3, 0, 8));
        service.reportStatus(elevator("C", 0, 0, 8));

        // Ο επιβάτης είναι στον όροφο 4: πιο κοντά είναι ο B (απόσταση 1)
        assertEquals("B", service.chooseElevator(new TripRequest(4, 8)));
    }

    // Τεστ 6: ο γεμάτος ανελκυστήρας προσπερνιέται
    @Test
    public void chooseElevatorSkipsFullElevator() {
        // A στον ίδιο όροφο με τον επιβάτη αλλά γεμάτος, B πιο μακριά με χώρο
        service.reportStatus(elevator("A", 4, 8, 8));
        service.reportStatus(elevator("B", 7, 1, 8));

        assertEquals("B", service.chooseElevator(new TripRequest(4, 8)));
    }

    // Τεστ 7: αν δεν έχει αναφερθεί κανένας ανελκυστήρας, δίνει εξαίρεση
    @Test
    public void chooseElevatorThrowsWhenNoElevators() {
        assertThrows(IllegalStateException.class,
                () -> service.chooseElevator(new TripRequest(4, 8)));
    }

    // Τεστ 8: αν όλοι είναι γεμάτοι, δίνει εξαίρεση
    @Test
    public void chooseElevatorThrowsWhenAllFull() {
        service.reportStatus(elevator("A", 2, 8, 8));
        service.reportStatus(elevator("B", 6, 10, 10));

        assertThrows(IllegalStateException.class,
                () -> service.chooseElevator(new TripRequest(4, 8)));
    }

    // Τεστ 9: στην αρχή δεν υπάρχει κανένας ανελκυστήρας
    @Test
    public void noElevatorsAtStart() {
        assertEquals(0, service.getElevators().length);
    }

    // Τεστ 10: σωστή κατάσταση αποθηκεύεται και φαίνεται στη getElevators
    @Test
    public void reportStatusSavesElevator() {
        service.reportStatus(elevator("C", 5, 0, 8));

        ElevatorStatus[] elevators = service.getElevators();

        // Υπάρχει ακριβώς ένας ανελκυστήρας και είναι ο C στον όροφο 5
        assertEquals(1, elevators.length);
        assertEquals("C", elevators[0].getId());
        assertEquals(5, elevators[0].getFloor());
    }

    // Τεστ 11: νέα αναφορά του ίδιου ανελκυστήρα αντικαθιστά την παλιά
    @Test
    public void newReportReplacesOldOne() {
        // Ο A αναφέρει ότι είναι στον όροφο 2, μετά ότι είναι στον 6
        service.reportStatus(elevator("A", 2, 0, 8));
        service.reportStatus(elevator("A", 6, 0, 8));

        ElevatorStatus[] elevators = service.getElevators();

        // Παραμένει ένας ανελκυστήρας, με τον νέο όροφο
        assertEquals(1, elevators.length);
        assertEquals(6, elevators[0].getFloor());
    }

    // Τεστ 12: γράμματα A και T (τα όρια) γίνονται δεκτά
    @Test
    public void reportStatusAcceptsFirstAndLastLetter() {
        service.reportStatus(elevator("A", 0, 0, 8));
        service.reportStatus(elevator("T", 0, 0, 8));

        ElevatorStatus[] elevators = service.getElevators();

        // Το registry τους επιστρέφει με τη σειρά των γραμμάτων: πρώτα A, μετά T
        assertEquals(2, elevators.length);
        assertEquals("A", elevators[0].getId());
        assertEquals("T", elevators[1].getId());
    }

    // Τεστ 13: λάθος γράμματα δίνουν εξαίρεση και δεν αποθηκεύονται
    @Test
    public void reportStatusRejectsWrongId() {
        // Γράμμα μετά το T
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("Z", 0, 0, 8)));
        // Δύο γράμματα
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("AB", 0, 0, 8)));
        // Κενό
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("", 0, 0, 8)));
        // Πεζό γράμμα
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator("a", 0, 0, 8)));
        // Χωρίς γράμμα (null)
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(elevator(null, 0, 0, 8)));

        // Κανένας από αυτούς δεν αποθηκεύτηκε
        assertEquals(0, service.getElevators().length);
    }

    // Τεστ 14: αν δεν υπάρχει κατάσταση (null), δίνει εξαίρεση
    @Test
    public void reportStatusRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.reportStatus(null));
    }

    // Τεστ 15: η getConfig επιστρέφει τις ρυθμίσεις που δώσαμε στον κατασκευαστή
    @Test
    public void getConfigReturnsStartingConfig() {
        assertEquals(config, service.getConfig());
    }

    // Τεστ 16: η setConfig αλλάζει τις ρυθμίσεις
    @Test
    public void setConfigChangesConfig() {
        service.setConfig(Config.defaults());

        // Οι προεπιλεγμένες ρυθμίσεις είναι 5 ανελκυστήρες, 30 όροφοι
        assertEquals(5, service.getConfig().elevators());
        assertEquals(30, service.getConfig().floors());
    }

    // Τεστ 17: μετά την αλλαγή ρυθμίσεων, ο έλεγχος ορόφων χρησιμοποιεί τις νέες
    @Test
    public void submitRequestUsesNewConfig() {
        // Με 10 ορόφους ο 20 δεν υπάρχει
        assertThrows(IllegalArgumentException.class,
                () -> service.submitRequest(new TripRequest(0, 20)));

        // Αλλάζουμε σε 30 ορόφους: τώρα ο 20 υπάρχει
        service.setConfig(new Config(4, 30, "nearest"));
        assertEquals(1, service.submitRequest(new TripRequest(0, 20)));
    }

    // Τεστ 18: αν δεν υπάρχουν ρυθμίσεις (null), δίνει εξαίρεση
    @Test
    public void setConfigRejectsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> service.setConfig(null));
    }
}

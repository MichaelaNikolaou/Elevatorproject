package gr.aueb.elevators.central.registry;

import gr.aueb.elevators.central.model.ElevatorStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ElevatorRegistryTest {

    @Test
    void updateStoresTheElevator() {
        ElevatorRegistry registry = new ElevatorRegistry();

        // Register elevator A
        registry.update(new ElevatorStatus("A", "http://localhost:9000", 0, 8));

        // It must appear in the list of all elevators
        ElevatorStatus[] all = registry.getAll();
        assertEquals(1, all.length);
        assertEquals("A", all[0].getId());
    }

    @Test
    void elevatorThatJustReportedIsAlive() {
        ElevatorRegistry registry = new ElevatorRegistry();
        registry.update(new ElevatorStatus("A", "http://localhost:9000", 0, 8));

        // A reported just now, B never reported
        assertTrue(registry.isAlive("A"));
        assertFalse(registry.isAlive("B"));
    }

    @Test
    void getAliveReturnsTheReportedElevators() {
        ElevatorRegistry registry = new ElevatorRegistry();

        // Two elevators report
        registry.update(new ElevatorStatus("A", "http://localhost:9000", 0, 8));
        registry.update(new ElevatorStatus("B", "http://localhost:9001", 5, 8));

        // Both are alive
        ElevatorStatus[] alive = registry.getAlive();
        assertEquals(2, alive.length);
    }

    @Test
    void rejectsInvalidId() {
        ElevatorRegistry registry = new ElevatorRegistry();

        // Valid ids are the letters A to T only
        assertThrows(IllegalArgumentException.class,
                () -> registry.update(new ElevatorStatus("Z", "http://localhost:9025", 0, 8)));
        assertThrows(IllegalArgumentException.class,
                () -> registry.isAlive("1"));
    }
}



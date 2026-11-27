package gr.aueb.elevators.central.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ConfigTest {

    @Test
    void defaultsAreCorrect() {
        // The default settings of the system
        Config config = Config.defaults();

        assertEquals(5, config.elevators());
        assertEquals(30, config.floors());
        assertEquals("nearest", config.strategy());
    }

    @Test
    void hasFloorChecksTheRange() {
        // 30 floors means floors 0 to 29
        Config config = Config.defaults();

        assertTrue(config.hasFloor(0));
        assertTrue(config.hasFloor(29));
        assertFalse(config.hasFloor(30));
        assertFalse(config.hasFloor(-1));
    }
    @Test
    void rejectsWrongNumberOfElevators() {
        // Allowed: 2 to 20 elevators
        assertThrows(IllegalArgumentException.class, () -> new Config(1, 30, "nearest"));
        assertThrows(IllegalArgumentException.class, () -> new Config(21, 30, "nearest"));
    }

    @Test
    void rejectsWrongNumberOfFloors() {
        // Allowed: 3 to 200 floors
        assertThrows(IllegalArgumentException.class, () -> new Config(5, 2, "nearest"));
        assertThrows(IllegalArgumentException.class, () -> new Config(5, 201, "nearest"));
    }

    @Test
    void rejectsUnknownStrategy() {
        // Only "nearest" is supported
        assertThrows(IllegalArgumentException.class, () -> new Config(5, 30, "cost"));
    }
}



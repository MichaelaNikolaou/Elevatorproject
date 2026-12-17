package gr.aueb.elevators.elevator.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CabinConfigTest {

    private CabinConfig config;

    @BeforeEach
    void setUp() {
        config = new CabinConfig();
    }

    @Test
    void startsWithTheDefaultValues() {
        assertEquals(1000, config.getFloorTimeMs());
        assertEquals(500, config.getDoorTimeMs());
        assertEquals(8, config.getCapacity());
        assertEquals(30, config.getFloors());
    }

    @Test
    void defaultAddressesAreTheAgreedPorts() {
        assertEquals("http://localhost:8000", CabinConfig.DEFAULT_CENTRAL_URL);
        assertEquals("http://localhost:7000", CabinConfig.DEFAULT_EVALUATION_URL);
    }

    @Test
    void portIs9000PlusThePositionOfTheLetter() {
        assertEquals(9001, CabinConfig.portFor("A"));
        assertEquals(9002, CabinConfig.portFor("B"));
        assertEquals(9003, CabinConfig.portFor("C"));
        assertEquals(9020, CabinConfig.portFor("T"));
    }

    @Test
    void updateChangesOnlyTheValuesThatAreGiven() {
        config.update(200, null, null, null);

        assertEquals(200, config.getFloorTimeMs());
        assertEquals(500, config.getDoorTimeMs());
        assertEquals(8, config.getCapacity());
        assertEquals(30, config.getFloors());
    }

    @Test
    void updateCanChangeAllValuesTogether() {
        config.update(300, 100, 4, 50);

        assertEquals(300, config.getFloorTimeMs());
        assertEquals(100, config.getDoorTimeMs());
        assertEquals(4, config.getCapacity());
        assertEquals(50, config.getFloors());
    }

    @Test
    void updateRejectsValuesThatAreNotPositive() {
        assertThrows(IllegalArgumentException.class, () -> config.update(0, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> config.update(null, -5, null, null));
        assertThrows(IllegalArgumentException.class, () -> config.update(null, null, 0, null));
    }

    @Test
    void updateRejectsFloorsOutsideTheLimits() {
        assertThrows(IllegalArgumentException.class, () -> config.update(null, null, null, 2));
        assertThrows(IllegalArgumentException.class, () -> config.update(null, null, null, 201));

        // 3 and 200 are the limits and they are allowed.
        config.update(null, null, null, 3);
        assertEquals(3, config.getFloors());
        config.update(null, null, null, 200);
        assertEquals(200, config.getFloors());
    }

    @Test
    void ifOneValueIsWrongNothingChanges() {
        // The first value is correct, the second is wrong: the whole update is refused.
        assertThrows(IllegalArgumentException.class, () -> config.update(500, 0, null, null));

        assertEquals(1000, config.getFloorTimeMs());
        assertEquals(500, config.getDoorTimeMs());
    }

    @Test
    void hasFloorAcceptsFloorsFromZeroToFloorsMinusOne() {
        assertTrue(config.hasFloor(0));
        assertTrue(config.hasFloor(29));
        assertFalse(config.hasFloor(30));
        assertFalse(config.hasFloor(-1));
    }

    @Test
    void hasFloorFollowsTheNewNumberOfFloors() {
        config.update(null, null, null, 10);

        assertTrue(config.hasFloor(9));
        assertFalse(config.hasFloor(10));
    }
}

package gr.aueb.elevators.central.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import org.junit.jupiter.api.Test;

class JsonTest {

    private final Json json = new Json();

    // ---------- Config ----------

    @Test
    void parsesAValidConfig() {
        Config config = json.parseConfig("{\"elevators\":5,\"floors\":30,\"strategy\":\"nearest\"}");

        assertEquals(5, config.elevators());
        assertEquals(30, config.floors());
        assertEquals("nearest", config.strategy());
    }

    @Test
    void rejectsConfigOutsideTheLimits() {
        // 50 elevators is not allowed, so the Config constructor fails.
        assertThrows(IllegalArgumentException.class,
                () -> json.parseConfig("{\"elevators\":50,\"floors\":30,\"strategy\":\"nearest\"}"));
    }

    @Test
    void rejectsTextThatIsNotJson() {
        assertThrows(IllegalArgumentException.class, () -> json.parseConfig("hello"));
    }

    @Test
    void writesConfigAsJson() {
        String text = json.configToJson(new Config(5, 30, "nearest"));

        assertEquals("{\"elevators\":5,\"floors\":30,\"strategy\":\"nearest\"}", text);
    }

    // ---------- Config update (PUT /config) ----------

    @Test
    void updateChangesOnlyTheGivenField() {
        Config current = Config.defaults();

        Config updated = json.parseConfigUpdate("{\"floors\":50}", current);

        assertEquals(50, updated.floors());
        assertEquals(5, updated.elevators());
        assertEquals("nearest", updated.strategy());
    }

    @Test
    void rejectsUpdateOutsideTheLimits() {
        assertThrows(IllegalArgumentException.class,
                () -> json.parseConfigUpdate("{\"floors\":500}", Config.defaults()));
    }

    @Test
    void rejectsUpdateThatIsNotAnObject() {
        assertThrows(IllegalArgumentException.class,
                () -> json.parseConfigUpdate("5", Config.defaults()));
    }

    // ---------- TripRequest ----------

    @Test
    void parsesAValidTripRequest() {
        TripRequest trip = json.parseTripRequest("{\"from\":0,\"to\":5}");

        assertEquals(0, trip.from());
        assertEquals(5, trip.to());
    }

    @Test
    void rejectsTripWithSameFromAndTo() {
        assertThrows(IllegalArgumentException.class,
                () -> json.parseTripRequest("{\"from\":3,\"to\":3}"));
    }

    @Test
    void rejectsTripWithMissingField() {
        assertThrows(IllegalArgumentException.class,
                () -> json.parseTripRequest("{\"from\":3}"));
    }

    // ---------- ElevatorStatus ----------

    @Test
    void parsesAnElevatorStatus() {
        ElevatorStatus status = json.parseStatus(
                "{\"id\":\"A\",\"url\":\"http://localhost:9001\",\"floor\":3,\"capacity\":8}");

        assertEquals("A", status.getId());
        assertEquals(3, status.getFloor());
    }

    @Test
    void ignoresFieldsItDoesNotKnow() {
        // The extra field "color" must not break the parsing.
        ElevatorStatus status = json.parseStatus(
                "{\"id\":\"B\",\"url\":\"http://localhost:9002\",\"floor\":1,\"capacity\":8,\"color\":\"red\"}");

        assertEquals("B", status.getId());
    }

    @Test
    void writesElevatorsAsJson() {
        ElevatorStatus a = new ElevatorStatus("A", "http://localhost:9001", 0, 8);
        ElevatorStatus b = new ElevatorStatus("B", "http://localhost:9002", 5, 8);

        String text = json.elevatorsToJson(
                new ElevatorStatus[] { a, b },
                new boolean[] { true, false });

        assertTrue(text.startsWith("{\"elevators\":["));
        assertTrue(text.contains("\"id\":\"A\""));
        assertTrue(text.contains("\"alive\":true"));
        assertTrue(text.contains("\"alive\":false"));
    }

    @Test
    void rejectsElevatorsAndAliveOfDifferentSize() {
        ElevatorStatus a = new ElevatorStatus("A", "http://localhost:9001", 0, 8);

        assertThrows(IllegalArgumentException.class,
                () -> json.elevatorsToJson(new ElevatorStatus[] { a }, new boolean[] {}));
    }
}



   

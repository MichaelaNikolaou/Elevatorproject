package gr.aueb.elevators.elevator.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.model.CabinState;
import gr.aueb.elevators.elevator.model.CabinStatus;
import gr.aueb.elevators.elevator.model.MoveDirection;
import org.junit.jupiter.api.Test;

class JsonUtilTest {

    @Test
    void statusToJsonHasTheFieldsOfTheAgreedInterface() {
        CabinStatus status = new CabinStatus("C", "http://localhost:9003", 3, MoveDirection.UP,
                CabinState.MOVING, 1, 8, 2, 7);

        String expected = "{\"id\":\"C\",\"url\":\"http://localhost:9003\",\"floor\":3,"
                + "\"direction\":\"UP\",\"state\":\"MOVING\",\"load\":1,\"capacity\":8,"
                + "\"activeRequests\":2,\"nextStop\":7}";

        assertEquals(expected, JsonUtil.statusToJson(status));
    }

    @Test
    void statusToJsonShowsMinusOneWhenThereIsNoNextStop() {
        CabinStatus status = new CabinStatus("A", "http://localhost:9001", 0, MoveDirection.IDLE,
                CabinState.IDLE, 0, 8, 0, -1);

        String expected = "{\"id\":\"A\",\"url\":\"http://localhost:9001\",\"floor\":0,"
                + "\"direction\":\"IDLE\",\"state\":\"IDLE\",\"load\":0,\"capacity\":8,"
                + "\"activeRequests\":0,\"nextStop\":-1}";

        assertEquals(expected, JsonUtil.statusToJson(status));
    }

    @Test
    void configToJsonShowsTheFourSettings() {
        CabinConfig config = new CabinConfig();

        String expected = "{\"floorTimeMs\":1000,\"doorTimeMs\":500,\"capacity\":8,\"floors\":30}";

        assertEquals(expected, JsonUtil.configToJson(config));
    }

    @Test
    void eventToJsonHasTheFieldsOfTheAgreedInterface() {
        String expected = "{\"requestId\":1,\"elevator\":\"C\",\"type\":\"PICKED_UP\","
                + "\"floor\":3,\"time\":1764250000000}";

        assertEquals(expected, JsonUtil.eventToJson(1, "C", "PICKED_UP", 3, 1764250000000L));
    }

    @Test
    void okIsTheAgreedAnswer() {
        assertEquals("{\"ok\":true}", JsonUtil.ok());
    }

    @Test
    void errorPutsTheMessageInTheErrorField() {
        assertEquals("{\"error\":\"Elevator is full\"}", JsonUtil.error("Elevator is full"));
    }

    @Test
    void errorEscapesQuotesAndBackslashes() {
        assertEquals("{\"error\":\"say \\\"hi\\\"\"}", JsonUtil.error("say \"hi\""));
        assertEquals("{\"error\":\"a\\\\b\"}", JsonUtil.error("a\\b"));
    }

    @Test
    void getIntFindsANumber() {
        assertEquals(Integer.valueOf(2), JsonUtil.getInt("{\"from\":2}", "from"));
    }

    @Test
    void getIntFindsTheRightFieldWhenThereAreManyFields() {
        String json = "{\"requestId\":1,\"from\":0,\"to\":5}";

        assertEquals(Integer.valueOf(1), JsonUtil.getInt(json, "requestId"));
        assertEquals(Integer.valueOf(0), JsonUtil.getInt(json, "from"));
        assertEquals(Integer.valueOf(5), JsonUtil.getInt(json, "to"));
    }

    @Test
    void getIntReadsNegativeNumbers() {
        assertEquals(Integer.valueOf(-4), JsonUtil.getInt("{\"floor\":-4}", "floor"));
    }

    @Test
    void getIntAcceptsSpacesAroundTheColon() {
        assertEquals(Integer.valueOf(7), JsonUtil.getInt("{ \"to\" :  7 }", "to"));
    }

    @Test
    void getIntReturnsNullWhenTheFieldDoesNotExist() {
        assertNull(JsonUtil.getInt("{\"from\":2}", "to"));
    }

    @Test
    void getIntReturnsNullWhenTheValueIsNotANumber() {
        assertNull(JsonUtil.getInt("{\"to\":\"five\"}", "to"));
    }

    @Test
    void getIntReturnsNullForAnEmptyText() {
        assertNull(JsonUtil.getInt("", "to"));
    }
}

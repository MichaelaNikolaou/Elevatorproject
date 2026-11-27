package gr.aueb.elevators.central.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;

public class Json {

    // The tool that converts between JSON text and Java objects.
    private final ObjectMapper mapper = new ObjectMapper();

    public Json() {
        // Ignore extra fields that other systems may send, we only read what we need.
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    // Text -> TripRequest, e.g. {"from":0,"to":5}
    public TripRequest parseTripRequest(String text) {
        try {
            // Read the text as a tree first, to check that both fields exist.
            JsonNode node = mapper.readTree(text);
            if (!node.has("from") || !node.has("to")) {
                throw new IllegalArgumentException("from and to are required");
            }
            return mapper.readValue(text, TripRequest.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("invalid request");
        }
    }

    // Text -> ElevatorStatus (the report an elevator sends every 300 ms)
    public ElevatorStatus parseStatus(String text) {
        try {
            return mapper.readValue(text, ElevatorStatus.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("invalid status");
        }
    }

    // Text -> Config, e.g. {"elevators":5,"floors":30,"strategy":"nearest"}
    public Config parseConfig(String text) {
        try {
            return mapper.readValue(text, Config.class);
        } catch (Exception e) {
            throw new IllegalArgumentException("invalid config");
        }
    }

    // Config -> text
    public String configToJson(Config config) {
        try {
            return mapper.writeValueAsString(config);
        } catch (Exception e) {
            throw new IllegalArgumentException("cannot write config");
        }
    }

    // Array of elevators -> text, for GET /elevators
    public String elevatorsToJson(ElevatorStatus[] elevators) {
        try {
            return mapper.writeValueAsString(elevators);
        } catch (Exception e) {
            throw new IllegalArgumentException("cannot write elevators");
        }
    }
}


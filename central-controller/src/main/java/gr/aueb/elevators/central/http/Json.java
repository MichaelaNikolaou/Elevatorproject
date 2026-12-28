package gr.aueb.elevators.central.http;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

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
    
    // Text -> new Config for PUT /config. Only the fields that are in the text change,
    // the others keep the value they have in "current". e.g. {"floors":50}
    public Config parseConfigUpdate(String text, Config current) {
        try {
            JsonNode node = mapper.readTree(text);
            if (!node.isObject()) {
                throw new IllegalArgumentException("config must be an object");
            }

            int elevators = current.elevators();
            int floors = current.floors();
            String strategy = current.strategy();

            if (node.has("elevators")) {
                elevators = node.get("elevators").asInt();
            }
            if (node.has("floors")) {
                floors = node.get("floors").asInt();
            }
            if (node.has("strategy")) {
                strategy = node.get("strategy").asText();
            }

            // The Config constructor checks the limits.
            return new Config(elevators, floors, strategy);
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
    // Elevators -> text for GET /elevators, e.g. {"elevators":[{"id":"A",...,"alive":true}]}
    // alive[i] tells if elevators[i] is working.
    public String elevatorsToJson(ElevatorStatus[] elevators, boolean[] alive) {
        try {
            if (elevators.length != alive.length) {
                throw new IllegalArgumentException("sizes do not match");
            }

            ObjectNode root = mapper.createObjectNode();
            ArrayNode list = root.putArray("elevators");

            for (int i = 0; i < elevators.length; i++) {
                // Turn the elevator into a JSON object, then add the alive field to it.
                ObjectNode node = mapper.valueToTree(elevators[i]);
                node.put("alive", alive[i]);
                list.add(node);
            }

            return mapper.writeValueAsString(root);
        } catch (Exception e) {
            throw new IllegalArgumentException("cannot write elevators");
        }
    }
    
    //minima lathous se morfi json
    public String errorToJson(String message) {
    try {
        ObjectNode node = mapper.createObjectNode();
        node.put("error", message);
        return mapper.writeValueAsString(node);
    } catch (Exception e) {
        return "{\"error\":\"internal error\"}";
    }
    }
}

package gr.aueb.elevators.elevator.api;

import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.model.CabinStatus;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Makes JSON text and reads numbers from JSON text, without any external library.
public class JsonUtil {

    // {"id":"C","url":"http://localhost:9003","floor":3,...}
    public static String statusToJson(CabinStatus s) {
        return "{\"id\":\"" + s.getId() + "\""
                + ",\"url\":\"" + s.getUrl() + "\""
                + ",\"floor\":" + s.getFloor()
                + ",\"direction\":\"" + s.getDirection() + "\""
                + ",\"state\":\"" + s.getState() + "\""
                + ",\"load\":" + s.getLoad()
                + ",\"capacity\":" + s.getCapacity()
                + ",\"activeRequests\":" + s.getActiveRequests()
                + ",\"nextStop\":" + s.getNextStop()
                + "}";
    }

    // {"floorTimeMs":1000,"doorTimeMs":500,"capacity":8,"floors":30}
    public static String configToJson(CabinConfig c) {
        return "{\"floorTimeMs\":" + c.getFloorTimeMs()
                + ",\"doorTimeMs\":" + c.getDoorTimeMs()
                + ",\"capacity\":" + c.getCapacity()
                + ",\"floors\":" + c.getFloors()
                + "}";
    }

    // {"requestId":1,"elevator":"C","type":"PICKED_UP","floor":3,"time":1764250000000}
    public static String eventToJson(int requestId, String elevator, String type, int floor, long time) {
        return "{\"requestId\":" + requestId
                + ",\"elevator\":\"" + elevator + "\""
                + ",\"type\":\"" + type + "\""
                + ",\"floor\":" + floor
                + ",\"time\":" + time
                + "}";
    }

    // {"ok":true}
   public static String ok() {
        return "{\"ok\":true}";
    }

    // {"error":"message"}
    public static String error(String message) {
        String safe = message.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"error\":\"" + safe + "\"}";
    }

    // Finds a whole number in the JSON text, e.g. getInt("{\"from\":2}", "from") returns 2.
    // Returns null if the field does not exist.
    public static Integer getInt(String json, String field) {
        Pattern pattern = Pattern.compile("\"" + field + "\"\\s*:\\s*(-?\\d+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }
}


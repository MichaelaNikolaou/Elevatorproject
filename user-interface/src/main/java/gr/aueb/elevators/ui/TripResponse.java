package gr.aueb.elevators.ui;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record TripResponse(String elevatorId, String raw) {

    private static final Pattern ELEVATOR =
            Pattern.compile("\"elevator\"\\s*\"([A-Za-z]+)\"");

    public static TripResponse parse(String body) {
        Matcher m = ELEVATOR.matcher(body);
        String id = m.find() ? m.group(1) : null;
        return new TripResponse(id, body);
    }

    public boolean hasElevator() {
        return elevatorId != null;
    }
}

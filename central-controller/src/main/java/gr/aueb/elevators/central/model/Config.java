package gr.aueb.elevators.central.model;

public record Config(int elevators, int floors, String strategy) {

    // This block runs every time a Config is created and checks the limits.
    public Config {
        // Between 2 and 20 elevators.
        if (elevators < 2 || elevators > 20) {
            throw new IllegalArgumentException("elevators must be between 2 and 20");
        }
        // Between 3 and 200 floors.
        if (floors < 3 || floors > 200) {
            throw new IllegalArgumentException("floors must be between 3 and 200");
        }
        // The only allowed strategy is "nearest".
        if (!"nearest".equals(strategy)) {
            throw new IllegalArgumentException("strategy must be nearest");
        }
    }

    // The settings used when the program starts: 5 elevators, 30 floors, "nearest".
    public static Config defaults() {
        return new Config(5, 30, "nearest");
    }

    // Floors are numbered from 0 (ground floor) to floors - 1.
    public boolean hasFloor(int floor) {
        return floor >= 0 && floor < floors;
    }

    
}

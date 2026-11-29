package gr.aueb.elevators.ui;

import java.util.Scanner; 

public class Main {
    private static final int MAX_FLOOR = 29; // temporary, later from GET /config

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: <installation floor> [central url]");
            return;
        }
        int floor;
        try {
            floor = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("The installation floor must be a number.");
            return;
        }
        String url = args.length > 1 ? args[1] : "http://localhost:8000";
        
        RequestClient client = new RequestClient(url);
        try (Scanner in = new Scanner(System.in)) {   
        while (true) {
            System.out.print("Destination floor (or -1 to quit): ");
            if (!in.hasNext()) {
                break;
            }
            if (!in.hasNextInt()) {
                System.out.println("Please enter a number.");
                in.next();
                continue;
            }
            int to = in.nextInt();
            if (to == -1) {
                break;
            }
            if (to < 0 || to > MAX_FLOOR || to == floor) {
                System.out.println("Floors must be between 0 and " + MAX_FLOOR
                        + " and different from " + floor + ".");
                continue;
            }

            String answer = client.sendRequest(floor, to);
            if (answer == null) {
                System.out.println("The central controller is not reachable.");
            } else {
                System.out.println("Response: " + answer);
            }
        }
        }
    }
}

package gr.aueb.elevators.ui;

import java.util.Scanner;

public class ConsoleUi {
    private final RequestClient client;
    private final int floor;
    private final int maxFloor;

    public ConsoleUi(RequestClient client, int floor, int maxFloor) {
        this.client = client;
        this.floor = floor;
        this.maxFloor = maxFloor;
    }

    public void run() {
        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                System.out.print("Destination floor (or-1 to quit): ");
                if (!in.hasNextInt()) {
                    System.out.println("Please enter a number.");
                    in.next();
                    continue;
                }
                int to = in.nextInt();
                if (to == -1) {
                    break;
                }
                if (to < 0 || to > maxFloor || to == floor) {
                    System.out.println("Floor must be between 0 and " + maxFloor + " and different from " + floor + ".");
                    continue;
                }

                String body = client.sendRequest(floor, to);
                if (body == null) {
                    System.out.println("The central controller is not reachable.");
                    continue;
                }
                TripResponse response = TripResponse.parse(body);
                if (response.hasElevator()) {
                    System.out.println("Elevator " + response.elevatorId() + "is coming.");
                } else {
                    System.out.println("Response: " + response.raw());
                }
            }
        }
    }
}
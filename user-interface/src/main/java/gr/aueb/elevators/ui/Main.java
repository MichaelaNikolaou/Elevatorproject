package gr.aueb.elevators.ui;

import java.util.Scanner; 

public class Main {
    private static final int MAX_FLOOR = 29; // default config: 30 floors, numbered 0...29

    public static void main (String[] args) {
        RequestClient client = new RequestClient("http://localhost:8080");
        Scanner in = new Scanner (System.in);

        while (true) {
            System.out.print("From floor (or -1 to quit): ");
            if (!in.hasNextInt()) {
                System.out.println("Please enter a number.");
                in.next();
                continue;
            }
            int from = in.nextInt();
            if (from == -1) {
                break;
            }

            System.out.print("To floor: ");
            if (!in.hasNextInt()) {
                System.out.println("Please enter a number.");
                in.next();
                continue;
            }
            int to = in.nextInt();

            if (from < 0 || from > MAX_FLOOR || to < 0 || to > MAX_FLOOR || from == to) {
                System.out.println("Floors must be between 0 and " + MAX_FLOOR + "and different.");
                continue;
            }

            String answer = client.sendRequest(from, to);
            if (answer == null) {
                System.out.println("The central controller is not reachable.");
            } else {
                System.out.println("Response: " + answer);
            }
        }
    }
    }


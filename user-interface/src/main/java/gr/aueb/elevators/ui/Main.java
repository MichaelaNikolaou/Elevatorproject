package gr.aueb.elevators.ui;

import java.util.Scanner;

// Console user interface: the passenger types the floor where he is and
// the floor where he wants to go, and the central controller answers.
//
// Usage: Main [centralUrl]   (default: http://localhost:8000)
public class Main {

    private static final String DEFAULT_CENTRAL_URL = "http://localhost:8000";

    public static void main(String[] args) {
        // The address of the central controller can be given as an argument.
        String centralUrl = DEFAULT_CENTRAL_URL;
        if (args.length > 0) {
            centralUrl = args[0];
        }

        RequestClient client = new RequestClient(centralUrl);
        Scanner scanner = new Scanner(System.in);

        System.out.println("Elevator requests. Central controller: " + centralUrl);
        System.out.println("Type: <from> <to>   (for example: 0 5)");
        System.out.println("Type q to quit.");

        while (true) {
            System.out.print("> ");

            // Ctrl+D closes the input: stop the program politely.
            if (!scanner.hasNextLine()) {
                System.out.println();
                break;
            }
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) {
                continue;
            }
            if (line.equals("q")) {
                break;
            }

            // The line must have exactly two whole numbers.
            String[] parts = line.split("\\s+");
            if (parts.length != 2) {
                System.out.println("Please type two floors, for example: 0 5");
                continue;
            }

            int from;
            int to;
            try {
                from = Integer.parseInt(parts[0]);
                to = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                System.out.println("Floors must be whole numbers, for example: 0 5");
                continue;
            }

            if (from < 0 || to < 0) {
                System.out.println("Floors cannot be negative.");
                continue;
            }
            if (from == to) {
                System.out.println("The two floors must be different.");
                continue;
            }

            // Send the request. The central controller checks the floors too.
            String answer = client.sendRequest(from, to);
            if (answer == null) {
                System.out.println("The central controller does not answer. Is it running?");
            } else {
                System.out.println("Answer: " + answer);
            }
        }
        scanner.close();
        System.out.println("Bye!");
    }
}


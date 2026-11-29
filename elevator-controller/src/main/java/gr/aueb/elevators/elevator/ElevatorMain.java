package gr.aueb.elevators.elevator;

import gr.aueb.elevators.elevator.api.CentralClient;
import gr.aueb.elevators.elevator.api.ElevatorApiServer;
import gr.aueb.elevators.elevator.api.EvaluationClient;
import gr.aueb.elevators.elevator.devices.Display;
import gr.aueb.elevators.elevator.devices.Doors;
import gr.aueb.elevators.elevator.devices.Motor;
import gr.aueb.elevators.elevator.logic.Elevator;
import gr.aueb.elevators.elevator.logic.StopScheduler;
import gr.aueb.elevators.elevator.model.CabinConfig;
import java.io.IOException;

// Starts one elevator from the command line:
//   java ... ElevatorMain C
// The letter (A-T) decides the port: A=9001, B=9002, C=9003...
// Optional: a second argument for the central url and a third for the evaluation url.
public class ElevatorMain {

    public static void main(String[] args) {

        // 1. Read the letter.
        if (args.length < 1 || !args[0].matches("[A-Ta-t]")) {
            System.out.println("Usage: ElevatorMain <letter A-T> [centralUrl] [evaluationUrl]");
            return;
        }
        String id = args[0].toUpperCase();

        String centralUrl = CabinConfig.DEFAULT_CENTRAL_URL;
        if (args.length > 1) {
            centralUrl = args[1];
        }
        String evaluationUrl = CabinConfig.DEFAULT_EVALUATION_URL;
        if (args.length > 2) {
            evaluationUrl = args[2];
        }

        int port = CabinConfig.portFor(id);
        String url = "http://localhost:" + port;

        // 2. Create all the parts.
        CabinConfig config = new CabinConfig();
        StopScheduler scheduler = new StopScheduler();
        Motor motor = new Motor();
        Doors doors = new Doors();
        Display display = new Display();
        EvaluationClient evaluation = new EvaluationClient(evaluationUrl);
        CentralClient central = new CentralClient(centralUrl);

        Elevator elevator = new Elevator(id, url, config, scheduler, motor, doors, display, evaluation);
        ElevatorApiServer server = new ElevatorApiServer(elevator, config, port);

        // 3. Start the REST server.
        try {
            server.start();
        } catch (IOException e) {
            System.out.println("Can not start on port " + port + ": " + e.getMessage());
            return;
        }
        System.out.println("Elevator " + id + " listening on " + url);

        // 4. Start the elevator and the reports to the central controller (every 300 ms).
        Thread elevatorThread = new Thread(elevator);
        elevatorThread.setName("elevator-" + id);
        elevatorThread.start();
        central.startReporting(elevator, 300);
    }
}

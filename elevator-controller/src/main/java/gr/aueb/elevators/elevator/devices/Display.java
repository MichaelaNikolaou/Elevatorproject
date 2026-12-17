package gr.aueb.elevators.elevator.devices;

import gr.aueb.elevators.elevator.model.CabinStatus;

// Shows the status of the elevator in the terminal:
// the floor, the state and the next stop.
public class Display {

    private String lastLine = "";   // so we do not print the same line again and again

    // Prints the status, but only if something changed.
    public synchronized void show(CabinStatus status) {
        String nextStop = "-";
        if (status.getNextStop() >= 0) {
            nextStop = String.valueOf(status.getNextStop());
        }

        String line = "[Elevator " + status.getId() + "]"
                + " floor " + status.getFloor()
                + " | " + status.getDirection()
                + " | " + status.getState()
                + " | load " + status.getLoad() + "/" + status.getCapacity()
                + " | next stop: " + nextStop;

        if (!line.equals(lastLine)) {
            System.out.println(line);
            lastLine = line;
        }
    }
}


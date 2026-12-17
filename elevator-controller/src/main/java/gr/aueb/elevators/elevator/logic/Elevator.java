package gr.aueb.elevators.elevator.logic;

import gr.aueb.elevators.elevator.api.EvaluationClient;
import gr.aueb.elevators.elevator.devices.Display;
import gr.aueb.elevators.elevator.devices.Doors;
import gr.aueb.elevators.elevator.devices.Motor;
import gr.aueb.elevators.elevator.model.MoveDirection;
import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.model.CabinState;
import gr.aueb.elevators.elevator.model.CabinStatus;
import java.util.ArrayList;
import java.util.List;

// The brain of one elevator. It runs in its own thread (run) and repeats one simple loop:
//   1. choose the next stop
//   2. if we are there: open the doors, passengers get out and in, close the doors
//   3. otherwise: move one floor towards it
// The REST server and the status reporter run in other threads, so the methods that
// read or change the data are "synchronized" (one thread at a time).
public class Elevator implements Runnable {

    private final String id;
    private final String url;
    private final CabinConfig config;
    private final StopScheduler scheduler;
    private final Motor motor;
    private final Doors doors;
    private final Display display;
    private final EvaluationClient evaluation;

    private final List<Passenger> passengers = new ArrayList<>();   // waiting or travelling
    private int floor = 0;                                          // we start at the ground floor
    private MoveDirection direction = MoveDirection.IDLE;
    private CabinState state = CabinState.IDLE;
    private volatile boolean running = true;

    public Elevator(String id, String url, CabinConfig config, StopScheduler scheduler,
                    Motor motor, Doors doors, Display display, EvaluationClient evaluation) {
        this.id = id;
        this.url = url;
        this.config = config;
        this.scheduler = scheduler;
        this.motor = motor;
        this.doors = doors;
        this.display = display;
        this.evaluation = evaluation;
    }

    // ---------- Called by the REST server ----------

    // Accepts a passenger from the central controller.
    // Throws IllegalArgumentException for wrong data and IllegalStateException if we can not take it.
    public synchronized void acceptCommand(int requestId, int from, int to) {
        if (requestId < 1) {
            throw new IllegalArgumentException("requestId must be 1 or more");
        }
        if (!config.hasFloor(from) || !config.hasFloor(to)) {
            throw new IllegalArgumentException("Floor does not exist in this building");
        }
        if (from == to) {
            throw new IllegalArgumentException("Origin and destination must differ");
        }
        for (int i = 0; i < passengers.size(); i++) {
            if (passengers.get(i).getRequestId() == requestId) {
                throw new IllegalArgumentException("This requestId is already served");
            }
        }
        if (passengers.size() >= config.getCapacity()) {
            throw new IllegalStateException("Elevator is full");
        }

        passengers.add(new Passenger(requestId, from, to));
    }

    // Returns the current status (also used by the status reporter every 300 ms).
    public synchronized CabinStatus getStatus() {
        int load = 0;
        for (int i = 0; i < passengers.size(); i++) {
            if (passengers.get(i).isPickedUp()) {
                load = load + 1;
            }
        }
        int nextStop = scheduler.nextStop(passengers, floor, direction);

        return new CabinStatus(id, url, floor, direction, state,
                load, config.getCapacity(), passengers.size(), nextStop);
    }

    // ---------- The main loop ----------

    @Override
    public void run() {
        while (running) {
            step();
        }
    }

    // Stops the loop (used when the program closes).
    public void stop() {
        running = false;
    }

    // One round of the loop.
    private void step() {
        int target;

        synchronized (this) {
            target = scheduler.nextStop(passengers, floor, direction);
            if (target == -1) {
                // Nobody to serve: we rest.
                direction = MoveDirection.IDLE;
                state = CabinState.IDLE;
            }
        }

        if (target == -1) {
            display.show(getStatus());
            pause(50);
        } else if (target == floor) {
            serveFloor();
        } else {
            moveOneFloor(target);
        }
    }

    // Moves one floor up or down, towards the target floor.
    private void moveOneFloor(int target) {
        MoveDirection moveDirection;

        synchronized (this) {
            if (target > floor) {
                moveDirection = MoveDirection.UP;
            } else {
                moveDirection = MoveDirection.DOWN;
            }
            direction = moveDirection;
            state = CabinState.MOVING;
        }
        display.show(getStatus());

        motor.moveOneFloor(moveDirection, config.getFloorTimeMs());

        synchronized (this) {
            if (moveDirection == MoveDirection.UP) {
                floor = floor + 1;
            } else {
                floor = floor - 1;
            }
        }
        display.show(getStatus());
    }

    // Opens the doors, lets passengers get out and in, and closes the doors.
    private void serveFloor() {
        setState(CabinState.DOORS_OPENING);
        doors.open(config.getDoorTimeMs());

        setState(CabinState.DOORS_OPEN);
        exchangePassengers();
        doors.stayOpen(config.getDoorTimeMs());

        setState(CabinState.DOORS_CLOSING);
        doors.close(config.getDoorTimeMs());

        setState(CabinState.IDLE);
    }

    // First the passengers of this floor get out, then the waiting ones get in.
    // For each change we send one event to the evaluation system.
    private synchronized void exchangePassengers() {
        // Passengers get out (we go from the end, so removing is safe).
        for (int i = passengers.size() - 1; i >= 0; i--) {
            Passenger p = passengers.get(i);
            if (p.isPickedUp() && p.getTo() == floor) {
                passengers.remove(i);
                evaluation.sendEvent(p.getRequestId(), id, "DROPPED_OFF", floor);
            }
        }

        // Passengers get in.
        for (int i = 0; i < passengers.size(); i++) {
            Passenger p = passengers.get(i);
            if (!p.isPickedUp() && p.getFrom() == floor) {
                p.setPickedUp(true);
                evaluation.sendEvent(p.getRequestId(), id, "PICKED_UP", floor);
            }
        }
    }

    // Changes the state and shows it on the display.
    private void setState(CabinState newState) {
        synchronized (this) {
            state = newState;
        }
        display.show(getStatus());
    }

    // Waits for the given time.
    private void pause(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            running = false;
        }
    }
}


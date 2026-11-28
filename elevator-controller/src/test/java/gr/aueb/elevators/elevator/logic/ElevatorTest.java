package gr.aueb.elevators.elevator.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import gr.aueb.elevators.elevator.api.EvaluationClient;
import gr.aueb.elevators.elevator.devices.Display;
import gr.aueb.elevators.elevator.devices.Doors;
import gr.aueb.elevators.elevator.devices.Motor;
import gr.aueb.elevators.elevator.model.CabinConfig;
import gr.aueb.elevators.elevator.model.CabinState;
import gr.aueb.elevators.elevator.model.CabinStatus;
import gr.aueb.elevators.elevator.model.MoveDirection;
import gr.aueb.elevators.elevator.testutil.FakeServer;
import gr.aueb.elevators.elevator.testutil.Wait;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ElevatorTest {

    private CabinConfig config;
    private FakeServer evaluationServer;   // plays the role of the evaluation system
    private Elevator elevator;
    private Thread thread;

    @BeforeEach
    void setUp() throws IOException {
        config = new CabinConfig();
        config.update(2, 2, null, null);   // very fast floors and doors, so the tests are quick
        evaluationServer = new FakeServer(200);
        elevator = new Elevator("C", "http://localhost:9003", config, new StopScheduler(),
                new Motor(), new Doors(), new Display(),
                new EvaluationClient(evaluationServer.getUrl()));
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        elevator.stop();
        if (thread != null) {
            thread.join(2000);
        }
        evaluationServer.stop();
    }

    private void startElevator() {
        thread = new Thread(elevator);
        thread.start();
    }

    // ---------- Status ----------

    @Test
    void startsAtTheGroundFloorAndIdle() {
        CabinStatus status = elevator.getStatus();

        assertEquals("C", status.getId());
        assertEquals("http://localhost:9003", status.getUrl());
        assertEquals(0, status.getFloor());
        assertEquals(MoveDirection.IDLE, status.getDirection());
        assertEquals(CabinState.IDLE, status.getState());
        assertEquals(0, status.getLoad());
        assertEquals(8, status.getCapacity());
        assertEquals(0, status.getActiveRequests());
        assertEquals(-1, status.getNextStop());
    }

    // ---------- acceptCommand ----------

    @Test
    void acceptedCommandIsCountedAndTheNextStopIsTheWaitingFloor() {
        elevator.acceptCommand(1, 3, 5);

        CabinStatus status = elevator.getStatus();
        assertEquals(1, status.getActiveRequests());
        assertEquals(0, status.getLoad());       // the passenger is still waiting
        assertEquals(3, status.getNextStop());
    }

    @Test
    void rejectsARequestIdBelowOne() {
        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(0, 1, 2));
    }

    @Test
    void rejectsAFloorThatDoesNotExist() {
        // The building has 30 floors: 0 .. 29.
        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(1, 0, 30));
        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(2, -1, 5));
    }

    @Test
    void rejectsAnOriginEqualToTheDestination() {
        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(1, 4, 4));
    }

    @Test
    void rejectsTheSameRequestIdTwice() {
        elevator.acceptCommand(1, 0, 5);

        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(1, 2, 6));
    }

    @Test
    void rejectsACommandWhenTheElevatorIsFull() {
        config.update(null, null, 2, null);   // capacity 2
        elevator.acceptCommand(1, 0, 5);
        elevator.acceptCommand(2, 0, 6);

        assertThrows(IllegalStateException.class, () -> elevator.acceptCommand(3, 0, 7));
        assertEquals(2, elevator.getStatus().getActiveRequests());
    }

    @Test
    void aRejectedCommandIsNotAddedToTheRequests() {
        assertThrows(IllegalArgumentException.class, () -> elevator.acceptCommand(1, 0, 99));

        assertEquals(0, elevator.getStatus().getActiveRequests());
    }

    // ---------- The movement ----------

    @Test
    void takesAPassengerFromTheStartFloorToTheDestination() {
        startElevator();
        elevator.acceptCommand(1, 0, 2);

        boolean arrived = Wait.until(() -> {
            CabinStatus s = elevator.getStatus();
            return s.getFloor() == 2 && s.getActiveRequests() == 0 && s.getState() == CabinState.IDLE;
        }, 10000);

        assertTrue(arrived);
        assertEquals(0, elevator.getStatus().getLoad());
    }

    @Test
    void carriesThePassengerUpwardsAfterPickingHimUp() {
        config.update(100, 2, null, null);   // slower floors, so we can watch the movement
        startElevator();
        elevator.acceptCommand(1, 0, 3);

        boolean travelling = Wait.until(() -> {
            CabinStatus s = elevator.getStatus();
            return s.getLoad() == 1 && s.getDirection() == MoveDirection.UP
                    && s.getState() == CabinState.MOVING && s.getNextStop() == 3;
        }, 5000);

        assertTrue(travelling);
    }

    @Test
    void goesDownWhenTheDestinationIsBelow() {
        config.update(100, 2, null, null);
        startElevator();
        elevator.acceptCommand(1, 0, 4);   // first it goes up to floor 4
        Wait.until(() -> elevator.getStatus().getFloor() == 4
                && elevator.getStatus().getActiveRequests() == 0, 10000);

        elevator.acceptCommand(2, 1, 0);   // then a passenger waits at floor 1

        boolean goingDown = Wait.until(() -> elevator.getStatus().getDirection() == MoveDirection.DOWN, 5000);
        assertTrue(goingDown);
    }

    @Test
    void sendsOnePickedUpAndOneDroppedOffEvent() {
        startElevator();
        elevator.acceptCommand(5, 0, 2);

        assertTrue(evaluationServer.waitForRequests(2, 10000));

        int pickedUp = 0;
        int droppedOff = 0;
        for (String body : evaluationServer.getBodies()) {
            if (body.contains("\"type\":\"PICKED_UP\"")) {
                pickedUp++;
                assertTrue(body.contains("\"floor\":0"));
            }
            if (body.contains("\"type\":\"DROPPED_OFF\"")) {
                droppedOff++;
                assertTrue(body.contains("\"floor\":2"));
            }
            assertTrue(body.contains("\"requestId\":5"));
            assertTrue(body.contains("\"elevator\":\"C\""));
        }
        assertEquals(1, pickedUp);
        assertEquals(1, droppedOff);
    }

    @Test
    void servesTwoPassengersOneAfterTheOther() {
        startElevator();
        elevator.acceptCommand(1, 0, 2);
        elevator.acceptCommand(2, 1, 3);

        boolean finished = Wait.until(() -> {
            CabinStatus s = elevator.getStatus();
            return s.getActiveRequests() == 0 && s.getState() == CabinState.IDLE && s.getFloor() == 3;
        }, 10000);

        assertTrue(finished);
        assertTrue(evaluationServer.waitForRequests(4, 5000));   // 2 pick-ups and 2 drop-offs
    }

    // ---------- stop ----------

    @Test
    void stopEndsTheThread() throws InterruptedException {
        startElevator();

        elevator.stop();
        thread.join(2000);

        assertFalse(thread.isAlive());
    }
}


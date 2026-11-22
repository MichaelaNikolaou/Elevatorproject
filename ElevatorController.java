
public class ElevatorController {

    private final ElevatorConfig config; // orofos, xoritikotita
    private final ElevatorStatus status; // kateuthinsi
    private Integer pendingDestination; // telikos proorismos
    private boolean boardingPending;  // orifos epivivasis
    

//constructor 
    public ElevatorController(ElevatorConfig config, int initialFloor) {
        if (config == null) {
            throw new IllegalArgumentException("Config must not be null");
        }
        if (!config.hasFloor(initialFloor)) {
            throw new IllegalArgumentException("Initial floor out of range: " + initialFloor);
        }

        this.config = config;
        this.status = new ElevatorStatus(
                config.id(),
                config.url(),
                initialFloor,
                config.capacity()
        );
        this.status.setDirection(Direction.IDLE);
        this.status.setElevatorState(ElevatorState.IDLE);
        this.status.setLoad(0);
        this.status.setActiveRequests(0);
        this.status.setNextStop(-1);
    }

    public ElevatorStatus getStatus() {
        return status;
    }

    public ElevatorConfig getConfig() {
        return config;
    }

    // Δέχεται ένα νέο αίτημα διαδρομής (από όροφο from στον όροφο to).
    public boolean acceptRequest(TripRequest request) {
        if (request == null) {
            return false;
        }
        if (!config.hasFloor(request.from()) || !config.hasFloor(request.to())) {
            return false;
        }
        if (status.getActiveRequests() > 0) {
            return false;
        }
        if (status.getLoad() >= status.getCapacity()) {
            return false;
        }

        status.setActiveRequests(1);
        this.pendingDestination = request.to();
        this.boardingPending = true;
        status.setNextStop(request.from());

        if (status.getFloor() == request.from()) {
            status.setDirection(Direction.IDLE);
            status.setElevatorState(ElevatorState.DOORS_OPEN);
        } else {
            updateDirectionToward(request.from());
            status.setElevatorState(ElevatorState.MOVING);
        }
        return true;
    } 

    // Εκτελεί ένα βήμα προσομοίωσης (κίνηση κατά 1 όροφο ή μετάβαση κατάστασης θυρών)
    public void step() {
        int currentFloor = status.getFloor();
        int nextStop = status.getNextStop();

        if (nextStop == -1) {
            status.setDirection(Direction.IDLE);
            status.setElevatorState(ElevatorState.IDLE);
            return;
        }

        switch (status.getState()) {
            case IDLE -> {
                updateDirectionToward(nextStop);
                status.setElevatorState(ElevatorState.MOVING);
            }
            case MOVING -> {
                if (currentFloor < nextStop) {
                    status.setDirection(Direction.UP);
                    status.setFloor(currentFloor + 1);
                } else if (currentFloor > nextStop) {
                    status.setDirection(Direction.DOWN);
                    status.setFloor(currentFloor - 1);
                }

                if (status.getFloor() == nextStop) {
                    status.setDirection(Direction.IDLE);
                    status.setElevatorState(ElevatorState.DOORS_OPENING);
                }
            }
            case DOORS_OPENING -> status.setElevatorState(ElevatorState.DOORS_OPEN);
            case DOORS_OPEN -> {
                if (boardingPending) {

                    // Επιβίβαση επιβάτη στον όροφο παραλαβής (from) και μετάβαση στον προορισμό (to)
                    boardingPending = false;
                    status.setLoad(Math.min(status.getLoad() + 1, status.getCapacity()));
                    if (pendingDestination != null) {
                        int destination = pendingDestination;
                        pendingDestination = null;
                        status.setNextStop(destination);
                        updateDirectionToward(destination);
                    } else {
                        status.setActiveRequests(0);
                        status.setNextStop(-1);
                        status.setDirection(Direction.IDLE);
                    }
                    status.setElevatorState(ElevatorState.DOORS_CLOSING);
                } else {

                    // Αποβίβαση επιβάτη στον όροφο προορισμού (to) και ολοκλήρωση αιτήματος
                    status.setLoad(Math.max(status.getLoad() - 1, 0));
                    status.setActiveRequests(0);
                    status.setNextStop(-1);
                    status.setDirection(Direction.IDLE);
                    status.setElevatorState(ElevatorState.DOORS_CLOSING);
                }
            }
            case DOORS_CLOSING -> {
                if (status.getNextStop() != -1) {
                    updateDirectionToward(status.getNextStop());
                    status.setElevatorState(ElevatorState.MOVING);
                } else {
                    status.setDirection(Direction.IDLE);
                    status.setElevatorState(ElevatorState.IDLE);
                }
            }
        }
    }

    private void updateDirectionToward(int targetFloor) {
        int currentFloor = status.getFloor();
        if (targetFloor > currentFloor) {
            status.setDirection(Direction.UP);
        } else if (targetFloor < currentFloor) {
            status.setDirection(Direction.DOWN);
        } else {
            status.setDirection(Direction.IDLE);
        }
    }
} 

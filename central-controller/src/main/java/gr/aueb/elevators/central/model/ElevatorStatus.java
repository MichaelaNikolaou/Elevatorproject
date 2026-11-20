package gr.aueb.elevators.central.model;

public class ElevatorStatus {
    
    private String id;                                // elevator's letter, e.g. "A"
    private String url;                               // elevator's address
    private int floor;                                // floor it is right now
    private Direction direction = Direction.IDLE;     // UP, DOWN ή IDLE
    private ElevatorState state = ElevatorState.IDLE;   // IDLE, MOVING, DOORS_OPEN...
    private int load = 0;                             // people are inside right now
    private int capacity;                             // maximum number of people
    private int activeRequests = 0;                   // how many requests it is currently serving
    private int nextStop = -1;                        // next stop (-1 if there is no one)

    public ElevatorStatus() {       // empty constructor for JSON
    }

    //constructor for try
    public ElevatorStatus(String id, String url, int floor, int capacity) {
        this.id = id;
        this.url = url;
        this.floor = floor;
        this.capacity = capacity;
    }

    //Getters
    public String getId() {
        return Id;
    }
    
    public String getUrl() {
        return url;
    }

    public int getFloor() {
        return floor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public int getLoad() {
        return load;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getActiveRequests() {
        return activeRequests;
    }

    public int getNextStop() {
        return nextStop;
    }

    //Setters
    public void setId(String id){
        this.id = id;
    }

    public void setUrl(String url){
        this.url = url;
    }

    public void setFloor(int floor){
        this.floor = floor;
    }

    public void setDirection(Direction direction){
        this.direction = direction;
    }

    public void setElevatorState(ElevatorState state){
        this.state = state;
    }

    public void setLoad(int load){
        this.load = load;
    }

    public void setCapacity(int capacity){
        this.capacity = capacity;
    }

    public void setActiveRequests(int activeRequests){
        this.activeRequests = activeRequests;
    }

    public void setNextStop(int nextStop){
        this.nextStop = nextStop;
    }

    //toStirng
    @Override 
    public String toString() {
        return "Elevator " + id 
        + " floor " + floor 
        + " direction " + direction 
        + " state " + state 
        + " load " + load + " people "
        + " maximum capacity " + capacity + " people "
        + " requests " + activeRequests
        + " next stop floor: " + nextStop;
    }




    

}

package gr.aueb.elevators.central.model;
//elevator status
public enum ElevatorState {
    
    IDLE,  //stopped, doors closed
    MOVING,
    DOORS_OPENING,
    DOORS_OPEN,
    DOORS_CLOSING
}

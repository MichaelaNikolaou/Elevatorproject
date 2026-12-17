package gr.aueb.elevators.elevator.model;

// What the elevator is doing right now. The names must be written exactly like this in the JSON.
public enum CabinState {
    IDLE,            // standing still, waiting
    MOVING,          // going to another floor
    DOORS_OPENING,   // the doors are opening
    DOORS_OPEN,      // the doors are open (passengers get in and out)
    DOORS_CLOSING    // the doors are closing
}
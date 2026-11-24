package gr.aueb.elevators.evaluation.model;

/* Ένα γεγονός που στέλνει ο ανελκυστήρας στο σύστημα αξιολόγησης */
public record ElevatorEvent(String elevator, EventType type, int floor, long timestamp) {

    public  ElevatorEvent{
        if (elevator == null || elevator.isBlank()) {
            throw new IllegalArgumentException("Λείπει το γράμμα του ανελκυστήρα ");
        }
        if (type == null) {
            throw new IllegalArgumentException("Λείπει το είδος του γεγονότος");
        }
        if (floor < 0) {
            throw new IllegalArgumentException("Ο όροφος δεν μπορεί να είναι αρνητικός");
        }
    }
}

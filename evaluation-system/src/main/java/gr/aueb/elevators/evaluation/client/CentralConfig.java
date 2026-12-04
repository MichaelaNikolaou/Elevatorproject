package gr.aueb.elevators.evaluation.client;

/** Οι ρυθμίσεις του κεντρικού, όπως τις επιστρέφει το GET/config */
public record CentralConfig(int elevators, int floors, String strategy) {
}

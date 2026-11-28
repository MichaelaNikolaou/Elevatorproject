package gr.aueb.elevators.evaluation.scenario;
/*Ένα αίτημα επιβάτη μέσα σε ένα σενάριο
timeMs: πόσα milliseconds μετά την αρχή του σεναρίου όπου εμφανίζεται ο επιβάτης
Οι όροφοι ξεκινούν απο το 0 */
public record PassengerRequest(int id, long timeMs, int from, int to) {
    public PassengerRequest {
        if (from < 0 || to <0) {
            throw new IllegalArgumentException("Ο όροφος δεν μπορεί να είναι αρνητικός");
        }
        if (from == to) {
            throw new IllegalArgumentException("Αφετηρία και προορισμός πρέπει να διαφέρουν");
        }
        if (timeMs < 0) {
            throw new IllegalArgumentException("Ο χρόνος δεν μπορεί να είναι αρνητικός");
        }
    }
    public boolean fitsIn(int floors) {
        return from < floors && to < floors;
    }
}


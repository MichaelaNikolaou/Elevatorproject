package gr.aueb.elevators.evaluation.model;

/**
 * Η διαδρομή ενός επιβάτη από το αίτημα μέχρι την άφιξη.
 * Οι χρόνοι είναι σε milliseconds.
 * Το -1 σημαίνει "Δεν έχει συμβεί ακόμα."
 */
public class Trip {

    private final int id;
    private final int from;
    private final int to;
    private final long requestTime;  // πότε πάτησε το κουμπί

    private String elevator = null;  // ποιος ανελκυστήρας του ανατέθηκε
    private long pickupTime = -1;  // πότε μπήκε στον ανελκυστήρα
    private long arrivalTime = -1;  // πότε έφτασε στον προορισμό

    public Trip(int id, int from, int to, long requestTime) {
        this.id = id;
        this.from = from;
        this.to = to;
        this.requestTime = requestTime;
    }

    //---- αλλαγές κατάστασης---
    /** Το central είπε σε ποιον ανελκυστήρα να πάει. */
    public void assign(String elevator) {
        this.elevator = elevator;
    }

    /** Ο ανελκυστήρας άνοιξε πόρτες στον όροφο αφετηρίας και ο επιβάτης μπήκε. */
    public void pickedUp(long time) {
        this.pickupTime = time;
    }

    /** Ο ανελκυστήρας άνοιξε πόρτες στον προορισμό και ο επιβάτης βγήκε. */
    public void arrived(long time){
        this.arrivalTime = time;
    }

    //---- ερωτήσεις ----

    public boolean isWaiting() {
        return pickupTime == -1;
    }

    public boolean isCompleted() {
        return arrivalTime != -1;
    }

    /** πόσο περίμενε μέχρι να έρθει ο ανελκυστήρας (ms), ή -1 αν δεν ήρθε ακόμα. */
    public long waitTime() {
        if (pickupTime == -1) {
            return -1;
        }
        return pickupTime - requestTime;
    }

    /** Πόσο κράτησε η διαδρομή μέσα στον ανελκυστήρα(ms), ή -1 αν δεν τελέιωσε. */
    public long travelTime() {
        if (pickupTime == -1 || arrivalTime == -1) {
            return -1;
        }
        return arrivalTime - pickupTime;
    }

    /** Συνολικός χρόνος από το πάτημα του κουμπιού μέχρι την άφιξη(ms), ή -1 αν δεν τελείωσε. */
    public long totalTime() {
        if (arrivalTime == -1){
            return -1;
        }
        return arrivalTime - requestTime;
    }

    //---- getters ----

    public int getId() { return id; }
    public int getFrom() {return from;}
    public int getTo() {return to; }
    public long getRequestTime() {return requestTime; }
    public  String getElevator() { return elevator;}
    public long getPickupTime() { return pickupTime; }
    public long getArrivalTime() { return arrivalTime;}

    @Override 
    public String toString() {
        return "Trip " + id + ";" + from + " -> " + to + ", ανελκυστήρας " + elevator + ", αναμονή " + waitTime() + " ms" + ", διαδρομή " + travelTime() + " ms";
    }
}

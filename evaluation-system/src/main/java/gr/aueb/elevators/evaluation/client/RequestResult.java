package gr.aueb.elevators.evaluation.client;

/**
 * Η απάντηση του κεντρικού στο POST/request
 * requestId: ο αριθμός που έδωσε το κεντρικό στο αίτημα
 * elevator: το γράμμα του ανελκυστήρα που ανατέθηκε (Α-Τ)
 */
public record RequestResult(int requestId, String elevator, int from, int to) {
}

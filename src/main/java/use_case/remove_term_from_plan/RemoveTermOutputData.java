package use_case.remove_term_from_plan;

import java.util.List;
import java.util.Objects;
import use_case.TermRow;

/** Updated planner terms and status after a remove-term request. */
public final class RemoveTermOutputData {
    private final List<TermRow> terms;
    private final String message;

    /** Creates a remove term output data. */
    public RemoveTermOutputData(List<TermRow> terms, String message) {
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<TermRow> getTerms() {
        return terms;
    }

    public String getMessage() {
        return message;
    }
}

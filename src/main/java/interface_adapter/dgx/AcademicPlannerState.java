package interface_adapter.dgx;

import use_case.TermRow;

import java.util.List;
import java.util.Objects;

/** Display data for the academic planner. It contains no domain entities. */
public final class AcademicPlannerState {
    private final List<TermRow> terms;
    private final String message;

    public AcademicPlannerState() {
        this(List.of(), "");
    }

    public AcademicPlannerState(List<TermRow> terms, String message) {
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

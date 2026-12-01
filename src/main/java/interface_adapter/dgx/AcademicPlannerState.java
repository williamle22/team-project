package interface_adapter.dgx;

import java.util.List;
import java.util.Objects;

/** Display data for the academic planner. */
public final class AcademicPlannerState {
    private final List<PlannerTerm> terms;
    private final String message;

    public AcademicPlannerState() {
        this(List.of(), "");
    }

    public AcademicPlannerState(List<PlannerTerm> terms, String message) {
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<PlannerTerm> getTerms() {
        return terms;
    }

    public String getMessage() {
        return message;
    }

}

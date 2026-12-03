package interface_adapter.dgx;

import java.util.List;
import java.util.Objects;

/** Display data for the academic planner. */
public final class AcademicPlannerState {
    private final List<PlannerTerm> terms;
    private final List<PlannerProgram> programs;
    private final String message;
    private final String programMessage;

    public AcademicPlannerState() {
        this(List.of(), List.of(), "", "");
    }

    public AcademicPlannerState(List<PlannerTerm> terms, String message) {
        this(terms, List.of(), message, "");
    }

    public AcademicPlannerState(List<PlannerTerm> terms, List<PlannerProgram> programs, String message) {
        this(terms, programs, message, "");
    }

    public AcademicPlannerState(List<PlannerTerm> terms, List<PlannerProgram> programs,
                                String message, String programMessage) {
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.programs = List.copyOf(Objects.requireNonNull(programs, "programs"));
        this.message = Objects.requireNonNull(message, "message");
        this.programMessage = Objects.requireNonNull(programMessage, "programMessage");
    }

    public List<PlannerTerm> getTerms() {
        return terms;
    }

    public List<PlannerProgram> getPrograms() { return programs; }

    public String getMessage() {
        return message;
    }

    public String getProgramMessage() { return programMessage; }

}

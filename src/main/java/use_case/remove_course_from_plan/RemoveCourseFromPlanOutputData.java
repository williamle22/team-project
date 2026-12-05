package use_case.remove_course_from_plan;

import use_case.TermRow;

import java.util.List;
import java.util.Objects;

public final class RemoveCourseFromPlanOutputData {
    private final List<TermRow> terms;
    private final String message;

    public RemoveCourseFromPlanOutputData(List<TermRow> terms, String message) {
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<TermRow> getTerms() { return terms; }
    public String getMessage() { return message; }
}

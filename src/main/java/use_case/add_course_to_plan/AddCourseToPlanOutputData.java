package use_case.add_course_to_plan;

import java.util.List;
import java.util.Objects;
import use_case.TermRow;

/** The display-ready term rows and message after adding a course. */
public final class AddCourseToPlanOutputData {
    private final List<TermRow> terms;
    private final String message;

    /** Creates a add course to plan output data. */
    public AddCourseToPlanOutputData(List<TermRow> terms, String message) {
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<TermRow> getTerms() {
        return terms;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AddCourseToPlanOutputData)) {
            return false;
        }
        AddCourseToPlanOutputData that = (AddCourseToPlanOutputData) o;
        return terms.equals(that.terms) && message.equals(that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(terms, message);
    }

    @Override
    public String toString() {
        return "AddCourseToPlanOutputData{" + terms + ", \"" + message + "\"}";
    }
}

package use_case;

import java.util.Objects;

/** A course entry displayed within a planner term. */
public final class CourseRow {
    private final String code;

    /** Creates a course row. */
    public CourseRow(String code) {
        this.code = Objects.requireNonNull(code, "code");
    }

    public String getCode() {
        return code;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CourseRow)) {
            return false;
        }
        CourseRow courseRow = (CourseRow) o;
        return code.equals(courseRow.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}

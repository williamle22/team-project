package use_case;

import java.util.Objects;
import java.util.UUID;

/** A course entry displayed within a planner term. */
public final class CourseRow {
    private final UUID plannedCourseId;
    private final String code;

    /** Creates a course row. */
    public CourseRow(UUID plannedCourseId, String code) {
        this.plannedCourseId = Objects.requireNonNull(plannedCourseId, "plannedCourseId");
        this.code = Objects.requireNonNull(code, "code");
    }

    public UUID getPlannedCourseId() {
        return plannedCourseId;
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
        return plannedCourseId.equals(courseRow.plannedCourseId) && code.equals(courseRow.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plannedCourseId, code);
    }

    @Override
    public String toString() {
        return "CourseRow{" + code + ", id=" + plannedCourseId + "}";
    }
}

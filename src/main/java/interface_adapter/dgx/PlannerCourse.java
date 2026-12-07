package interface_adapter.dgx;

import java.util.Objects;
import java.util.UUID;

public final class PlannerCourse {
    private final UUID plannedCourseId;
    private final String code;

    public PlannerCourse(UUID plannedCourseId, String code) {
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
        if (!(o instanceof PlannerCourse)) {
            return false;
        }
        PlannerCourse that = (PlannerCourse) o;
        return plannedCourseId.equals(that.plannedCourseId) && code.equals(that.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plannedCourseId, code);
    }

    @Override
    public String toString() {
        return "PlannerCourse{" + code + ", id=" + plannedCourseId + "}";
    }
}

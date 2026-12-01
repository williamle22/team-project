package use_case.build_timetable;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** The plan to build a timetable for, and optionally a section choice to save first. */
public final class BuildTimetableInputData {
    private final UUID planId;
    private final UUID plannedCourseId;
    private final String activityType;
    private final String activityCode;

    private BuildTimetableInputData(UUID planId, UUID plannedCourseId, String activityType, String activityCode) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.plannedCourseId = plannedCourseId;
        this.activityType = activityType;
        this.activityCode = activityCode;
    }

    /** Returns input that builds the timetable for plan {@code planId} without changing the plan. */
    public static BuildTimetableInputData show(UUID planId) {
        return new BuildTimetableInputData(planId, null, null, null);
    }

    /**
     * Returns input that sets the {@code activityType} section of planned course {@code plannedCourseId} to
     * {@code activityCode}, then builds the timetable. A {@code null} {@code activityCode} clears the choice.
     */
    public static BuildTimetableInputData choose(UUID planId, UUID plannedCourseId, String activityType,
                                                 String activityCode) {
        return new BuildTimetableInputData(planId, Objects.requireNonNull(plannedCourseId, "plannedCourseId"),
                Objects.requireNonNull(activityType, "activityType"), activityCode);
    }

    public UUID getPlanId() {
        return planId;
    }

    public Optional<UUID> getPlannedCourseId() {
        return Optional.ofNullable(plannedCourseId);
    }

    public Optional<String> getActivityType() {
        return Optional.ofNullable(activityType);
    }

    public Optional<String> getActivityCode() {
        return Optional.ofNullable(activityCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BuildTimetableInputData)) {
            return false;
        }
        BuildTimetableInputData that = (BuildTimetableInputData) o;
        return planId.equals(that.planId) && Objects.equals(plannedCourseId, that.plannedCourseId)
                && Objects.equals(activityType, that.activityType) && Objects.equals(activityCode, that.activityCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, plannedCourseId, activityType, activityCode);
    }

    @Override
    public String toString() {
        return "BuildTimetableInputData{" + planId + ", plannedCourseId=" + plannedCourseId + ", activityType="
                + activityType + ", activityCode=" + activityCode + "}";
    }
}

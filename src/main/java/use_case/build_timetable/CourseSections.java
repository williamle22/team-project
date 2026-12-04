package use_case.build_timetable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** One course in the timetable, with its section options for each activity type. */
public final class CourseSections {
    private final UUID plannedCourseId;
    private final String code;
    private final String placementLabel;
    private final List<ActivityChoice> activities;

    /** Creates one course's entry. {@code placementLabel} is the course's placement as display text. */
    public CourseSections(UUID plannedCourseId, String code, String placementLabel, List<ActivityChoice> activities) {
        this.plannedCourseId = Objects.requireNonNull(plannedCourseId, "plannedCourseId");
        this.code = Objects.requireNonNull(code, "code");
        this.placementLabel = Objects.requireNonNull(placementLabel, "placementLabel");
        this.activities = List.copyOf(Objects.requireNonNull(activities, "activities"));
    }

    public UUID getPlannedCourseId() {
        return plannedCourseId;
    }

    public String getCode() {
        return code;
    }

    public String getPlacementLabel() {
        return placementLabel;
    }

    public List<ActivityChoice> getActivities() {
        return activities;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CourseSections)) {
            return false;
        }
        CourseSections that = (CourseSections) o;
        return plannedCourseId.equals(that.plannedCourseId) && code.equals(that.code)
                && placementLabel.equals(that.placementLabel) && activities.equals(that.activities);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plannedCourseId, code, placementLabel, activities);
    }

    @Override
    public String toString() {
        return "CourseSections{" + code + " " + placementLabel + ", " + plannedCourseId + ", activities=" + activities
                + "}";
    }
}

package use_case.remove_course_from_plan;

import java.util.Objects;
import java.util.UUID;

/** Identifies a planned course by its code and the term it is being dragged from. */
public final class RemoveCourseFromPlanInputData {
    private final UUID planId;
    private final String courseCode;
    private final String sourceSeason;
    private final int sourceYear;

    /** Creates a remove course from plan input data. */
    public RemoveCourseFromPlanInputData(UUID planId, String courseCode, String sourceSeason, int sourceYear) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.sourceSeason = Objects.requireNonNull(sourceSeason, "sourceSeason");
        if (sourceYear < 1) {
            throw new IllegalArgumentException("sourceYear must be positive");
        }
        this.sourceYear = sourceYear;
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getSourceSeason() {
        return sourceSeason;
    }

    public int getSourceYear() {
        return sourceYear;
    }
}

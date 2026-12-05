package use_case.add_course_to_plan;

import entity.term.AcademicTerm;
import java.util.Objects;
import java.util.UUID;

/** The plan, course, and term for one add-course request. */
public final class AddCourseToPlanInputData {
    private final UUID planId;
    private final String courseCode;
    private final AcademicTerm targetTerm;
    private final AcademicTerm sourceTerm;

    /** Creates a add course to plan input data. */
    public AddCourseToPlanInputData(UUID planId, String courseCode, AcademicTerm targetTerm) {
        this(planId, courseCode, targetTerm, null);
    }

    /** Creates a add course to plan input data. */
    public AddCourseToPlanInputData(UUID planId, String courseCode, AcademicTerm targetTerm, AcademicTerm sourceTerm) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.targetTerm = Objects.requireNonNull(targetTerm, "targetTerm");
        this.sourceTerm = sourceTerm;
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    /** Returns the requested term. */
    public AcademicTerm getTargetTerm() {
        return targetTerm;
    }

    /** Returns the source term for a move, or null when this request adds a catalog course. */
    public AcademicTerm getSourceTerm() {
        return sourceTerm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AddCourseToPlanInputData)) {
            return false;
        }
        AddCourseToPlanInputData that = (AddCourseToPlanInputData) o;
        return planId.equals(that.planId) && courseCode.equals(that.courseCode)
                && Objects.equals(targetTerm, that.targetTerm) && Objects.equals(sourceTerm, that.sourceTerm);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, courseCode, targetTerm, sourceTerm);
    }

    @Override
    public String toString() {
        return "AddCourseToPlanInputData{" + planId + ", " + courseCode + ", " + targetTerm + "}";
    }
}

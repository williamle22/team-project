package use_case.record_grades;

import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.UUID;

public final class GradesOutputData {
    private final UUID planId;
    private final List<CourseGradeData> courses;
    private final OptionalDouble cgpa;
    private final double creditsCompleted;

    public GradesOutputData(UUID planId, List<CourseGradeData> courses, OptionalDouble cgpa, double creditsCompleted) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.courses = List.copyOf(Objects.requireNonNull(courses, "courses"));
        this.cgpa = Objects.requireNonNull(cgpa, "cgpa");
        this.creditsCompleted = creditsCompleted;
    }

    public UUID getPlanId() {
        return planId;
    }

    public List<CourseGradeData> getCourses() {
        return courses;
    }

    public OptionalDouble getCgpa() {
        return cgpa;
    }

    public double getCreditsCompleted() {
        return creditsCompleted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GradesOutputData)) {
            return false;
        }
        GradesOutputData that = (GradesOutputData) o;
        return Double.compare(that.creditsCompleted, creditsCompleted) == 0
                && planId.equals(that.planId)
                && courses.equals(that.courses)
                && cgpa.equals(that.cgpa);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, courses, cgpa, creditsCompleted);
    }

    @Override
    public String toString() {
        return "GradesOutputData{" + planId + ", courses=" + courses.size()
                + ", cgpa=" + cgpa + ", creditsCompleted=" + creditsCompleted + "}";
    }
}
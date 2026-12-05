package use_case.build_timetable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A plan's timetable. {@code terms} has an entry for each term that the loaded courses cover. {@code courses} holds the
 * loaded courses in plan order, and {@code warnings} doesn't include the overlap sentences in {@code terms}.
 */
public final class BuildTimetableOutputData {
    private final UUID planId;
    private final List<TermTimetable> terms;
    private final List<CourseSections> courses;
    private final List<String> warnings;

    /** Creates the timetable for the plan with ID {@code planId}. */
    public BuildTimetableOutputData(UUID planId, List<TermTimetable> terms, List<CourseSections> courses,
                                    List<String> warnings) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
        this.courses = List.copyOf(Objects.requireNonNull(courses, "courses"));
        this.warnings = List.copyOf(Objects.requireNonNull(warnings, "warnings"));
    }

    public UUID getPlanId() {
        return planId;
    }

    public List<TermTimetable> getTerms() {
        return terms;
    }

    public List<CourseSections> getCourses() {
        return courses;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BuildTimetableOutputData)) {
            return false;
        }
        BuildTimetableOutputData that = (BuildTimetableOutputData) o;
        return planId.equals(that.planId) && terms.equals(that.terms) && courses.equals(that.courses)
                && warnings.equals(that.warnings);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, terms, courses, warnings);
    }

    @Override
    public String toString() {
        return "BuildTimetableOutputData{" + planId + ", terms=" + terms + ", courses=" + courses + ", warnings="
                + warnings + "}";
    }
}

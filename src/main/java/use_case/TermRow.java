package use_case;

import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Season;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Display-ready data for one term in a plan. */
public final class TermRow {
    private final int year;
    private final Season season;
    private final List<CourseRow> courses;

    /** Creates a term row. */
    public TermRow(int year, Season season, List<CourseRow> courses) {
        this.year = year;
        this.season = Objects.requireNonNull(season, "season");
        this.courses = List.copyOf(Objects.requireNonNull(courses, "courses"));
    }

    /** Builds planner rows from a plan in reverse chronological order. */
    public static List<TermRow> fromPlan(Plan plan) {
        Objects.requireNonNull(plan, "plan");
        List<AcademicTerm> terms = new ArrayList<>(plan.getTerms());
        Collections.reverse(terms);
        List<TermRow> rows = new ArrayList<>();
        for (AcademicTerm term : terms) {
            List<CourseRow> courses = new ArrayList<>();
            for (PlannedCourse course : plan.coursesIn(term)) {
                courses.add(new CourseRow(course.getId(), course.getCode()));
            }
            rows.add(new TermRow(term.getYear(), term.getSeason(), courses));
        }
        return List.copyOf(rows);
    }

    public int getYear() {
        return year;
    }

    public Season getSeason() {
        return season;
    }

    public List<CourseRow> getCourses() {
        return courses;
    }

    /** Returns the label. */
    public String getLabel() {
        String name = season.name().toLowerCase();
        return Character.toUpperCase(name.charAt(0)) + name.substring(1) + " " + year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TermRow)) {
            return false;
        }
        TermRow termRow = (TermRow) o;
        return year == termRow.year && season == termRow.season && courses.equals(termRow.courses);
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, season, courses);
    }

    @Override
    public String toString() {
        return "TermRow{" + getLabel() + ", " + courses + "}";
    }
}

package interface_adapter.dgx;

import java.util.List;
import java.util.Objects;

/** Immutable, display-ready term data owned by the planner interface adapter. */
public final class PlannerTerm {
    private final int year;
    private final String season;
    private final List<PlannerCourse> courses;

    /** Creates a planner term. */
    public PlannerTerm(int year, String season, List<PlannerCourse> courses) {
        this.year = year;
        this.season = Objects.requireNonNull(season, "season");
        this.courses = List.copyOf(Objects.requireNonNull(courses, "courses"));
    }

    public int getYear() {
        return year;
    }

    public String getSeason() {
        return season;
    }

    public List<PlannerCourse> getCourses() {
        return courses;
    }

    public String getLabel() {
        return Character.toUpperCase(season.charAt(0)) + season.substring(1).toLowerCase() + " " + year;
    }
}

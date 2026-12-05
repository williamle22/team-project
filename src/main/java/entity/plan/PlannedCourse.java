package entity.plan;

import entity.grades.CourseGrade;
import entity.term.Placement;
import entity.timetable.TimetableChoice;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * One course entry in a plan. It's immutable: the {@code with} methods return copies. {@code id} identifies the entry,
 * not the course, because a retake puts the same code in a plan twice. {@code equals} compares every field, including
 * {@code id}.
 */
public final class PlannedCourse {
    private final UUID id;
    private final String code;
    private final Placement placement;
    private final boolean crNcr;
    private final CourseGrade grade;
    private final TimetableChoice timetable;

    /** Creates an entry. {@code timetable} is {@code null} when the student hasn't chosen a timetable. */
    public PlannedCourse(UUID id, String code, Placement placement, boolean crNcr,
                         CourseGrade grade, TimetableChoice timetable) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.placement = Objects.requireNonNull(placement, "placement");
        this.crNcr = crNcr;
        this.grade = Objects.requireNonNull(grade, "grade");
        this.timetable = timetable;
    }

    /** Creates an entry with a new random id, not taken CR/NCR, with an empty grade and no timetable. */
    public static PlannedCourse create(String code, Placement placement) {
        return new PlannedCourse(UUID.randomUUID(), code, placement, false, CourseGrade.empty(), null);
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Placement getPlacement() {
        return placement;
    }

    /** Returns whether the student takes the course Credit/No Credit. */
    public boolean isCrNcr() {
        return crNcr;
    }

    public CourseGrade getGrade() {
        return grade;
    }

    /** Returns the chosen timetable, or empty if the student hasn't chosen one. */
    public Optional<TimetableChoice> getTimetable() {
        return Optional.ofNullable(timetable);
    }

    /** Returns a copy moved to {@code placement}. */
    public PlannedCourse withPlacement(Placement placement) {
        return new PlannedCourse(id, code, placement, crNcr, grade, timetable);
    }

    /** Returns a copy with the CR/NCR option set to {@code crNcr}. */
    public PlannedCourse withCrNcr(boolean crNcr) {
        return new PlannedCourse(id, code, placement, crNcr, grade, timetable);
    }

    /** Returns a copy with {@code grade} as its grade record. */
    public PlannedCourse withGrade(CourseGrade grade) {
        return new PlannedCourse(id, code, placement, crNcr, grade, timetable);
    }

    /** Returns a copy with {@code timetable} chosen, or with no timetable if {@code timetable} is {@code null}. */
    public PlannedCourse withTimetable(TimetableChoice timetable) {
        return new PlannedCourse(id, code, placement, crNcr, grade, timetable);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlannedCourse)) {
            return false;
        }
        PlannedCourse that = (PlannedCourse) o;
        return id.equals(that.id) && code.equals(that.code) && placement.equals(that.placement)
                && crNcr == that.crNcr && grade.equals(that.grade) && Objects.equals(timetable, that.timetable);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code, placement, crNcr, grade, timetable);
    }

    @Override
    public String toString() {
        return "PlannedCourse{" + code + ", " + placement + (crNcr ? ", CR/NCR" : "") + ", " + id + "}";
    }
}

package use_case.check_graduation;

import entity.evaluation.Status;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * The result of checking one plan. {@code degree} is the degree's line, with its rows as children, and
 * {@code combination} is the program combination's line. {@code programs} is in the plan's program order,
 * {@code warnings} apply to the whole plan, and {@code degreeNotes} are the degree's calendar notes. {@code completed}
 * lists the codes of passed courses and transfer credits. {@code placements} maps a course code to its term, such as
 * {@code "Fall 2025"}, or to {@code "transfer credit"}.
 */
public final class CheckGraduationOutputData {
    private final UUID planId;
    private final boolean projected;
    private final Status overall;
    private final RowLine degree;
    private final RowLine combination;
    private final List<String> warnings;
    private final List<String> degreeNotes;
    private final List<ProgramSummary> programs;
    private final List<String> completed;
    private final Map<String, String> placements;

    /**
     * Creates the result of checking one plan. {@code projected} is true if the whole plan counted, instead of
     * completed courses only.
     */
    public CheckGraduationOutputData(UUID planId, boolean projected, Status overall, RowLine degree,
            RowLine combination, List<String> warnings, List<String> degreeNotes, List<ProgramSummary> programs,
            List<String> completed, Map<String, String> placements) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.projected = projected;
        this.overall = Objects.requireNonNull(overall, "overall");
        this.degree = Objects.requireNonNull(degree, "degree");
        this.combination = Objects.requireNonNull(combination, "combination");
        this.warnings = List.copyOf(Objects.requireNonNull(warnings, "warnings"));
        this.degreeNotes = List.copyOf(Objects.requireNonNull(degreeNotes, "degreeNotes"));
        this.programs = List.copyOf(Objects.requireNonNull(programs, "programs"));
        this.completed = List.copyOf(Objects.requireNonNull(completed, "completed"));
        this.placements = Map.copyOf(Objects.requireNonNull(placements, "placements"));
    }

    public UUID getPlanId() {
        return planId;
    }

    public boolean isProjected() {
        return projected;
    }

    public Status getOverall() {
        return overall;
    }

    public RowLine getDegree() {
        return degree;
    }

    public RowLine getCombination() {
        return combination;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getDegreeNotes() {
        return degreeNotes;
    }

    public List<ProgramSummary> getPrograms() {
        return programs;
    }

    public List<String> getCompleted() {
        return completed;
    }

    public Map<String, String> getPlacements() {
        return placements;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CheckGraduationOutputData)) {
            return false;
        }
        CheckGraduationOutputData that = (CheckGraduationOutputData) o;
        return planId.equals(that.planId) && projected == that.projected && overall == that.overall
                && degree.equals(that.degree) && combination.equals(that.combination)
                && warnings.equals(that.warnings) && degreeNotes.equals(that.degreeNotes)
                && programs.equals(that.programs) && completed.equals(that.completed)
                && placements.equals(that.placements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, projected, overall, degree, combination, warnings, degreeNotes, programs,
                completed, placements);
    }

    @Override
    public String toString() {
        return "CheckGraduationOutputData{" + planId + (projected ? ", whole plan" : ", completed only") + ", "
                + overall + ", degree=" + degree.getStatus() + ", combination=" + combination.getStatus()
                + ", programs=" + programs + ", warnings=" + warnings + ", degreeNotes=" + degreeNotes
                + ", completed=" + completed + ", placements=" + placements + "}";
    }
}

package interface_adapter.check_graduation;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * What the planner's graduation results show for one plan. {@code warnings} apply to the whole plan, and
 * {@code degreeNotes} are the degree's calendar notes. If {@code error} isn't empty, the check failed and the other
 * fields are empty.
 */
public final class GraduationState {
    private UUID planId;
    private boolean projected;
    private String status = "";
    private String summary = "";
    private GraduationLineView degree;
    private GraduationLineView combination;
    private List<String> warnings = List.of();
    private List<String> degreeNotes = List.of();
    private List<ProgramView> programs = List.of();
    private String error = "";

    public UUID getPlanId() {
        return planId;
    }

    public void setPlanId(UUID planId) {
        this.planId = planId;
    }

    public boolean isProjected() {
        return projected;
    }

    public void setProjected(boolean projected) {
        this.projected = projected;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public GraduationLineView getDegree() {
        return degree;
    }

    public void setDegree(GraduationLineView degree) {
        this.degree = degree;
    }

    public GraduationLineView getCombination() {
        return combination;
    }

    public void setCombination(GraduationLineView combination) {
        this.combination = combination;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = List.copyOf(warnings);
    }

    public List<String> getDegreeNotes() {
        return degreeNotes;
    }

    public void setDegreeNotes(List<String> degreeNotes) {
        this.degreeNotes = List.copyOf(degreeNotes);
    }

    public List<ProgramView> getPrograms() {
        return programs;
    }

    public void setPrograms(List<ProgramView> programs) {
        this.programs = List.copyOf(programs);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GraduationState)) {
            return false;
        }
        GraduationState that = (GraduationState) o;
        return projected == that.projected && Objects.equals(planId, that.planId) && Objects.equals(status, that.status)
                && Objects.equals(summary, that.summary) && Objects.equals(degree, that.degree)
                && Objects.equals(combination, that.combination) && Objects.equals(warnings, that.warnings)
                && Objects.equals(degreeNotes, that.degreeNotes) && Objects.equals(programs, that.programs)
                && Objects.equals(error, that.error);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, projected, status, summary, degree, combination, warnings, degreeNotes, programs,
                error);
    }

    @Override
    public String toString() {
        return "GraduationState{" + planId + (projected ? ", whole plan" : ", completed only") + ", " + status + ", \""
                + summary + "\", " + programs.size() + " programs, warnings=" + warnings + ", degreeNotes="
                + degreeNotes + ", error=" + error + "}";
    }
}

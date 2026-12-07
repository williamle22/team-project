package interface_adapter.record_grades;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GradesState {
    private UUID planId;
    private List<GradeRow> rows = List.of();
    private String summary = "CGPA - · 0.0 credits completed";
    private String error = "";

    public UUID getPlanId() {
        return planId;
    }

    public void setPlanId(UUID planId) {
        this.planId = planId;
    }

    public List<GradeRow> getRows() {
        return rows;
    }

    public void setRows(List<GradeRow> rows) {
        this.rows = rows == null ? List.of() : List.copyOf(rows);
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = Objects.requireNonNullElse(summary, "");
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = Objects.requireNonNullElse(error, "");
    }

    public GradesState copy() {
        GradesState copy = new GradesState();
        copy.planId = this.planId;
        copy.rows = this.rows;
        copy.summary = this.summary;
        copy.error = this.error;
        return copy;
    }
}

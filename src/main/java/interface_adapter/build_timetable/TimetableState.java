package interface_adapter.build_timetable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * What the timetable view shows for one plan. If {@code message} isn't empty, the view shows it in place of the grids.
 * {@code warnings} includes the overlap sentences.
 */
public final class TimetableState {
    private UUID planId;
    private boolean loading;
    private List<TermGrid> terms = List.of();
    private List<SectionDropdown> dropdowns = List.of();
    private List<String> warnings = List.of();
    private String message = "";

    /** Creates a state with no plan, empty lists, and an empty message. */
    public TimetableState() {
    }

    /** Creates a copy of {@code other}. */
    public TimetableState(TimetableState other) {
        this.planId = other.planId;
        this.loading = other.loading;
        this.terms = other.terms;
        this.dropdowns = other.dropdowns;
        this.warnings = other.warnings;
        this.message = other.message;
    }

    public UUID getPlanId() {
        return planId;
    }

    public void setPlanId(UUID planId) {
        this.planId = planId;
    }

    public boolean isLoading() {
        return loading;
    }

    public void setLoading(boolean loading) {
        this.loading = loading;
    }

    public List<TermGrid> getTerms() {
        return terms;
    }

    public void setTerms(List<TermGrid> terms) {
        this.terms = List.copyOf(terms);
    }

    public List<SectionDropdown> getDropdowns() {
        return dropdowns;
    }

    public void setDropdowns(List<SectionDropdown> dropdowns) {
        this.dropdowns = List.copyOf(dropdowns);
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<String> warnings) {
        this.warnings = List.copyOf(warnings);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TimetableState)) {
            return false;
        }
        TimetableState that = (TimetableState) o;
        return loading == that.loading && Objects.equals(planId, that.planId) && Objects.equals(terms, that.terms)
                && Objects.equals(dropdowns, that.dropdowns) && Objects.equals(warnings, that.warnings)
                && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, loading, terms, dropdowns, warnings, message);
    }

    @Override
    public String toString() {
        return "TimetableState{" + planId + (loading ? ", loading" : "") + ", " + terms.size() + " terms, "
                + dropdowns.size() + " dropdowns, warnings=" + warnings + ", message=" + message + "}";
    }
}

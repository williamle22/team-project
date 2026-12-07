package use_case.check_eligibility;

import entity.term.AcademicTerm;
import java.util.List;
import java.util.Objects;

public final class PlanWarning {
    private final String text;
    private final List<AcademicTerm> terms;

    public PlanWarning(String text, List<AcademicTerm> terms) {
        this.text = Objects.requireNonNull(text, "text");
        this.terms = List.copyOf(Objects.requireNonNull(terms, "terms"));
    }

    public String getText() {
        return text;
    }

    public List<AcademicTerm> getTerms() {
        return terms;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlanWarning)) {
            return false;
        }
        PlanWarning that = (PlanWarning) o;
        return text.equals(that.text) && terms.equals(that.terms);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, terms);
    }

    @Override
    public String toString() {
        return "PlanWarning{\"" + text + "\", terms=" + terms + "}";
    }
}

package interface_adapter.record_grades;

import java.util.Objects;
import java.util.UUID;

public final class GradeRow {
    private final UUID id;
    private final String code;
    private final String term;
    private final String grade;
    private final String letter;
    private final boolean crNcr;

    public GradeRow(UUID id, String code, String term, String grade, String letter, boolean crNcr) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.term = Objects.requireNonNull(term, "term");
        this.grade = Objects.requireNonNull(grade, "grade");
        this.letter = Objects.requireNonNull(letter, "letter");
        this.crNcr = crNcr;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTerm() {
        return term;
    }

    public String getGrade() {
        return grade;
    }

    public String getLetter() {
        return letter;
    }

    public boolean isCrNcr() {
        return crNcr;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GradeRow)) {
            return false;
        }
        GradeRow that = (GradeRow) o;
        return crNcr == that.crNcr
                && id.equals(that.id)
                && code.equals(that.code)
                && term.equals(that.term)
                && grade.equals(that.grade)
                && letter.equals(that.letter);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code, term, grade, letter, crNcr);
    }

    @Override
    public String toString() {
        return "GradeRow{" + code + ", " + term + ", grade=" + grade
                + ", letter=" + letter + ", crNcr=" + crNcr + "}";
    }
}

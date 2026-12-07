package use_case.record_grades;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class CourseGradeData {
    private final UUID id;
    private final String code;
    private final String term;
    private final Integer grade;
    private final String letter;
    private final boolean crNcr;

    public CourseGradeData(UUID id, String code, String term, Integer grade, String letter, boolean crNcr) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.term = Objects.requireNonNull(term, "term");
        this.grade = grade;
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

    public Optional<Integer> getGrade() {
        return Optional.ofNullable(grade);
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
        if (!(o instanceof CourseGradeData)) {
            return false;
        }
        CourseGradeData that = (CourseGradeData) o;
        return crNcr == that.crNcr
                && id.equals(that.id)
                && code.equals(that.code)
                && term.equals(that.term)
                && Objects.equals(grade, that.grade)
                && letter.equals(that.letter);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, code, term, grade, letter, crNcr);
    }

    @Override
    public String toString() {
        return "CourseGradeData{" + code + ", " + term + ", grade=" + grade
                + ", letter=" + letter + ", crNcr=" + crNcr + "}";
    }
}

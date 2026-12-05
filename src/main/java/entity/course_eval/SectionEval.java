package entity.course_eval;

import entity.term.AcademicTerm;

import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * The evaluation of one section by one instructor. A co-taught section has one {@code SectionEval} for each
 * instructor, because their scores differ.
 */
public final class SectionEval {
    private final String courseCode;
    private final AcademicTerm term;
    private final String section;
    private final String instructor;
    private final int invited;
    private final int responses;
    private final Map<String, Double> scores;

    /**
     * Creates a section evaluation. {@code invited} is 0 when the source didn't say, so {@code responses} may be
     * larger than {@code invited}.
     *
     * @throws IllegalArgumentException if {@code invited} or {@code responses} is negative
     */
    public SectionEval(String courseCode, AcademicTerm term, String section, String instructor,
                       int invited, int responses, Map<String, Double> scores) {
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.term = Objects.requireNonNull(term, "term");
        this.section = Objects.requireNonNull(section, "section");
        this.instructor = Objects.requireNonNull(instructor, "instructor");
        if (invited < 0) {
            throw new IllegalArgumentException("invited must not be negative, was " + invited);
        }
        this.invited = invited;
        if (responses < 0) {
            throw new IllegalArgumentException("responses must not be negative, was " + responses);
        }
        this.responses = responses;
        this.scores = Map.copyOf(scores);
    }

    /** Returns the average answer (1 to 5) to the question, or empty if this term's form didn't ask it. */
    public OptionalDouble score(String itemId) {
        Double s = scores.get(itemId);
        if (s == null) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(s);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public AcademicTerm getTerm() {
        return term;
    }

    public String getSection() {
        return section;
    }

    public String getInstructor() {
        return instructor;
    }

    public int getInvited() {
        return invited;
    }

    public int getResponses() {
        return responses;
    }

    public Map<String, Double> getScores() {
        return scores;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SectionEval)) {
            return false;
        }
        SectionEval that = (SectionEval) o;
        return invited == that.invited && responses == that.responses && courseCode.equals(that.courseCode)
                && term.equals(that.term) && section.equals(that.section) && instructor.equals(that.instructor)
                && scores.equals(that.scores);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, term, section, instructor, invited, responses, scores);
    }

    @Override
    public String toString() {
        return "SectionEval{" + courseCode + ", " + term + ", " + section + ", " + instructor + ", "
                + responses + " of " + invited + "}";
    }
}
package use_case.view_course_evals;

import java.util.Objects;
import java.util.OptionalDouble;

/** One evaluated section and instructor, with the score for the "recommend" question when there is one. */
public final class SectionResult {
    private final String term;
    private final String section;
    private final String instructor;
    private final int invited;
    private final int responses;
    private final OptionalDouble recommend;

    public SectionResult(String term, String section, String instructor, int invited, int responses,
                         OptionalDouble recommend) {
        this.term = Objects.requireNonNull(term, "term");
        this.section = Objects.requireNonNull(section, "section");
        this.instructor = Objects.requireNonNull(instructor, "instructor");
        this.invited = invited;
        this.responses = responses;
        this.recommend = Objects.requireNonNull(recommend, "recommend");
    }

    public String getTerm() {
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

    public OptionalDouble getRecommend() {
        return recommend;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SectionResult)) {
            return false;
        }
        SectionResult that = (SectionResult) o;
        return invited == that.invited && responses == that.responses && term.equals(that.term)
                && section.equals(that.section) && instructor.equals(that.instructor)
                && recommend.equals(that.recommend);
    }

    @Override
    public int hashCode() {
        return Objects.hash(term, section, instructor, invited, responses, recommend);
    }

    @Override
    public String toString() {
        return "SectionResult{" + term + ", " + section + ", " + instructor + ", " + responses + " of "
                + invited + "}";
    }
}
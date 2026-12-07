package entity.course_eval;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * All evaluations of one course. {@code items} are the questions in the order to show them, even when the course
 * has no rows. {@code sections} are sorted newest first.
 */
public final class CourseEvals {
    private final String courseCode;
    private final List<EvalItem> items;
    private final List<SectionEval> sections;

    public CourseEvals(String courseCode, List<EvalItem> items, List<SectionEval> sections) {
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.items = List.copyOf(items);
        List<SectionEval> sorted = new ArrayList<>(sections);
        sorted.sort(Comparator.comparing(SectionEval::getTerm).reversed());
        this.sections = List.copyOf(sorted);
    }

    public boolean isEmpty() {
        return sections.isEmpty();
    }

    /**
     * Returns the average score for the question, weighted by each section's responses, so a 160-response lecture
     * counts more than a 6-response summer section. Sections that didn't ask the question are skipped. A co-taught
     * section counts once for each instructor, because each instructor has their own scores.
     */
    public OptionalDouble mean(String itemId) {
        double sum = 0;
        int responses = 0;
        for (SectionEval s : sections) {
            OptionalDouble score = s.score(itemId);
            if (score.isPresent()) {
                sum += score.getAsDouble() * s.getResponses();
                responses += s.getResponses();
            }
        }
        if (responses == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(sum / responses);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public List<EvalItem> getItems() {
        return items;
    }

    public List<SectionEval> getSections() {
        return sections;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CourseEvals)) {
            return false;
        }
        CourseEvals that = (CourseEvals) o;
        return courseCode.equals(that.courseCode) && items.equals(that.items) && sections.equals(that.sections);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, items, sections);
    }

    @Override
    public String toString() {
        return "CourseEvals{" + courseCode + ", " + items.size() + " items, " + sections.size() + " sections}";
    }
}
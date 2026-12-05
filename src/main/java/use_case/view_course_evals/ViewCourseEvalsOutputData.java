package use_case.view_course_evals;

import java.util.List;
import java.util.Objects;

/** What the interactor sends out: the per-question averages and the per-section rows. */
public final class ViewCourseEvalsOutputData {
    private final String courseCode;
    private final List<ItemResult> items;
    private final List<SectionResult> sections;

    public ViewCourseEvalsOutputData(String courseCode, List<ItemResult> items, List<SectionResult> sections) {
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.items = List.copyOf(items);
        this.sections = List.copyOf(sections);
    }

    public String getCourseCode() {
        return courseCode;
    }

    public List<ItemResult> getItems() {
        return items;
    }

    public List<SectionResult> getSections() {
        return sections;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ViewCourseEvalsOutputData)) {
            return false;
        }
        ViewCourseEvalsOutputData that = (ViewCourseEvalsOutputData) o;
        return courseCode.equals(that.courseCode) && items.equals(that.items) && sections.equals(that.sections);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, items, sections);
    }

    @Override
    public String toString() {
        return "ViewCourseEvalsOutputData{" + courseCode + ", " + items.size() + " items, " + sections.size()
                + " sections}";
    }
}
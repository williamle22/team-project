package interface_adapter.view_course_evals;

import java.util.List;
import java.util.Objects;

/**
 * What the course evaluations panel shows. If {@code message} isn't empty, the panel shows it instead of the
 * tables. Each row of {@code items} is [question, average]. Each row of {@code sections} is [term, section,
 * instructor, responses, recommend].
 */
public final class ViewCourseEvalsState {
    private String heading = "";
    private String overview = "";
    private List<List<String>> items = List.of();
    private List<List<String>> sections = List.of();
    private String message = "";

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public List<List<String>> getItems() {
        return items;
    }

    public void setItems(List<List<String>> items) {
        this.items = List.copyOf(items);
    }

    public List<List<String>> getSections() {
        return sections;
    }

    public void setSections(List<List<String>> sections) {
        this.sections = List.copyOf(sections);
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
        if (!(o instanceof ViewCourseEvalsState)) {
            return false;
        }
        ViewCourseEvalsState that = (ViewCourseEvalsState) o;
        return Objects.equals(heading, that.heading) && Objects.equals(overview, that.overview)
                && Objects.equals(items, that.items) && Objects.equals(sections, that.sections)
                && Objects.equals(message, that.message);
    }

    @Override
    public int hashCode() {
        return Objects.hash(heading, overview, items, sections, message);
    }

    @Override
    public String toString() {
        return "ViewCourseEvalsState{" + heading + ", " + items.size() + " items, " + sections.size()
                + " sections, " + message + "}";
    }
}
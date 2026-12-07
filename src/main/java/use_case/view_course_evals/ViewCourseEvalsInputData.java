package use_case.view_course_evals;

import java.util.Objects;

/** What the controller sends in: the code of the course whose evaluations to show. */
public final class ViewCourseEvalsInputData {
    private final String courseCode;

    public ViewCourseEvalsInputData(String courseCode) {
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
    }

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ViewCourseEvalsInputData)) {
            return false;
        }
        return courseCode.equals(((ViewCourseEvalsInputData) o).courseCode);
    }

    @Override
    public int hashCode() {
        return courseCode.hashCode();
    }

    @Override
    public String toString() {
        return "ViewCourseEvalsInputData{" + courseCode + "}";
    }
}
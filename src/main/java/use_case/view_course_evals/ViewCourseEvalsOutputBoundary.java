package use_case.view_course_evals;

public interface ViewCourseEvalsOutputBoundary {
    void prepareSuccessView(ViewCourseEvalsOutputData data);

    void prepareNoDataView(String courseCode);

    void prepareFailView(String message);
}
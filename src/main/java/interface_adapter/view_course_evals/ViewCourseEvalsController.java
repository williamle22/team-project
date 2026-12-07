package interface_adapter.view_course_evals;

import use_case.view_course_evals.ViewCourseEvalsInputBoundary;
import use_case.view_course_evals.ViewCourseEvalsInputData;

/** Starts Use Case 4 when the student opens a course's evaluations. */
public final class ViewCourseEvalsController {
    private final ViewCourseEvalsInputBoundary interactor;

    public ViewCourseEvalsController(ViewCourseEvalsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String courseCode) {
        interactor.execute(new ViewCourseEvalsInputData(courseCode));
    }
}
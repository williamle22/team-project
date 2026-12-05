package interface_adapter.view_course_details;

import use_case.view_course_details.ViewCourseDetailsInputBoundary;
import use_case.view_course_details.ViewCourseDetailsInputData;

/**
 * Starts Use Case 3 when the student selects a course.
 */
public final class ViewCourseDetailsController {
    private final ViewCourseDetailsInputBoundary interactor;

    public ViewCourseDetailsController(ViewCourseDetailsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String courseCode) {
        interactor.execute(new ViewCourseDetailsInputData(courseCode));
    }

}

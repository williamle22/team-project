package interface_adapter.view_course_evals;

import interface_adapter.ViewModel;

/** The view model for the course evaluations panel. */
public final class ViewCourseEvalsViewModel extends ViewModel<ViewCourseEvalsState> {
    public ViewCourseEvalsViewModel() {
        super("course evaluations");
        setState(new ViewCourseEvalsState());
    }
}
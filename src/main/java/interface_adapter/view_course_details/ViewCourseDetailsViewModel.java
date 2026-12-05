package interface_adapter.view_course_details;

import interface_adapter.ViewModel;

/**
 * View model for viewing course details
 */
public final class ViewCourseDetailsViewModel extends ViewModel<ViewCourseDetailsState> {
    public ViewCourseDetailsViewModel() {
        super("course details");
        setState(new ViewCourseDetailsState());
    }
}

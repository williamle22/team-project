package use_case.remove_course_from_plan;

/** Defines the output boundary for this use case. */
public interface RemoveCourseFromPlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(RemoveCourseFromPlanOutputData data);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}

package use_case.remove_course_from_plan;

/** Defines the input boundary for this use case. */
public interface RemoveCourseFromPlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(RemoveCourseFromPlanInputData input);
}

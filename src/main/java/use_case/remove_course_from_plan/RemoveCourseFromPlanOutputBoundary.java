package use_case.remove_course_from_plan;

public interface RemoveCourseFromPlanOutputBoundary {
    void prepareSuccessView(RemoveCourseFromPlanOutputData data);
    void prepareFailView(String message);
}

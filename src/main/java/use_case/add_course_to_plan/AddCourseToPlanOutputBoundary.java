package use_case.add_course_to_plan;

/** Defines the output boundary for this use case. */
public interface AddCourseToPlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(AddCourseToPlanOutputData data);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}

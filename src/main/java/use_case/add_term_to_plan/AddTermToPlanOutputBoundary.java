package use_case.add_term_to_plan;

/** Presents the result of adding a term to a plan. */
public interface AddTermToPlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(AddTermToPlanOutputData data);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}

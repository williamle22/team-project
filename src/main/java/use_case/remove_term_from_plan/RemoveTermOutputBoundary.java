package use_case.remove_term_from_plan;

/** Defines the output boundary for this use case. */
public interface RemoveTermOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(RemoveTermOutputData data);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}

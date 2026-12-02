package use_case.remove_term_from_plan;

public interface RemoveTermOutputBoundary {
    void prepareSuccessView(RemoveTermOutputData data);
    void prepareFailView(String message);
}

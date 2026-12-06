package use_case.add_term_to_plan;

/** Adds the next supported term to a plan. */
public interface AddTermToPlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(AddTermToPlanInputData input);
}

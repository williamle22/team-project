package use_case.build_timetable;

/**
 * Receives Use Case 11's results. For each build, the interactor calls {@link #prepareLoadingView()} first, then
 * exactly one of the other methods.
 */
public interface BuildTimetableOutputBoundary {
    void prepareLoadingView();

    void prepareSuccessView(BuildTimetableOutputData data);

    /**
     * The interactor calls this when the plan, or the course whose section is changing, no longer exists. The view
     * shows the message to the user.
     */
    void prepareFailView(String message);
}

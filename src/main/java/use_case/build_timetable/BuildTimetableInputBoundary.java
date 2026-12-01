package use_case.build_timetable;

/** Use Case 11: Build Timetable. */
public interface BuildTimetableInputBoundary {
    /**
     * Saves the input's section choice, if it has one, then builds the plan's timetable and sends it to the presenter.
     */
    void execute(BuildTimetableInputData input);
}

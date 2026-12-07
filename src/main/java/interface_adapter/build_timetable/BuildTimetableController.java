package interface_adapter.build_timetable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import use_case.build_timetable.BuildTimetableInputBoundary;
import use_case.build_timetable.BuildTimetableInputData;
import use_case.build_timetable.BuildTimetableOutputBoundary;

/**
 * Starts Use Case 11 on a background thread. If the use case throws, the controller shows a general error through the
 * presenter.
 */
public final class BuildTimetableController {
    private final BuildTimetableInputBoundary interactor;
    private final BuildTimetableOutputBoundary presenter;

    /** Creates a controller that reports unexpected errors to {@code presenter}. */
    public BuildTimetableController(BuildTimetableInputBoundary interactor, BuildTimetableOutputBoundary presenter) {
        this.interactor = interactor;
        this.presenter = presenter;
    }

    /**
     * Builds the timetable for plan {@code planId}. Call it each time the timetable opens, so it shows the plan's
     * latest courses.
     */
    public void open(UUID planId) {
        run(BuildTimetableInputData.show(planId));
    }

    /** Saves a section choice, then rebuilds the timetable. A {@code null} {@code activityCode} clears the choice. */
    public void choose(UUID planId, UUID plannedCourseId, String activityType, String activityCode) {
        run(BuildTimetableInputData.choose(planId, plannedCourseId, activityType, activityCode));
    }

    private void run(BuildTimetableInputData input) {
        CompletableFuture.runAsync(() -> interactor.execute(input)).exceptionally(e -> {
            e.printStackTrace();
            presenter.prepareFailView("Something went wrong building the timetable.");
            return null;
        });
    }
}

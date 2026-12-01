package interface_adapter.build_timetable;

import use_case.build_timetable.BuildTimetableInputBoundary;
import use_case.build_timetable.BuildTimetableInputData;
import use_case.build_timetable.BuildTimetableOutputBoundary;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class BuildTimetableController {
    private final BuildTimetableInputBoundary interactor;
    private final BuildTimetableOutputBoundary presenter;

    public BuildTimetableController(BuildTimetableInputBoundary interactor, BuildTimetableOutputBoundary presenter) {
        this.interactor = interactor;
        this.presenter = presenter;
    }

    public void open(UUID planId) {
        run(BuildTimetableInputData.show(planId));
    }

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

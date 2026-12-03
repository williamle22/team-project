package use_case.build_timetable;

import java.util.ArrayList;
import java.util.List;

class RecordingTimetablePresenter implements BuildTimetableOutputBoundary {
    final List<String> calls = new ArrayList<>();
    BuildTimetableOutputData data;
    String failMessage;

    @Override
    public void prepareLoadingView() {
        calls.add("loading");
    }

    @Override
    public void prepareSuccessView(BuildTimetableOutputData data) {
        calls.add("success");
        this.data = data;
    }

    @Override
    public void prepareFailView(String message) {
        calls.add("fail");
        failMessage = message;
    }
}

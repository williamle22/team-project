package use_case.build_timetable;

public interface BuildTimetableOutputBoundary {
    void prepareLoadingView();
    void prepareSuccessView(BuildTimetableOutputData data);
    void prepareFailView(String message);
}

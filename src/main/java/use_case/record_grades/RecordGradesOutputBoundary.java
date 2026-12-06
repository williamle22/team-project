package use_case.record_grades;

public interface RecordGradesOutputBoundary {
    void prepareSuccessView(GradesOutputData data);
    void prepareFailView(String message);
}

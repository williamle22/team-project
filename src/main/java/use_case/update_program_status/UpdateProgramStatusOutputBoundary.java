package use_case.update_program_status;

public interface UpdateProgramStatusOutputBoundary {
    void prepareSuccessView(UpdateProgramStatusOutputData data);
    void prepareProgramFailView(String message);
}

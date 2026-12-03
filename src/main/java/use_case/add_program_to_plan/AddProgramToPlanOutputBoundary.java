package use_case.add_program_to_plan;

public interface AddProgramToPlanOutputBoundary {
    void prepareSuccessView(AddProgramToPlanOutputData data);
    void prepareProgramFailView(String message);
}

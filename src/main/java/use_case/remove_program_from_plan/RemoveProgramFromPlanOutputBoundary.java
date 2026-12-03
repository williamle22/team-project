package use_case.remove_program_from_plan;

public interface RemoveProgramFromPlanOutputBoundary {
    void prepareSuccessView(RemoveProgramFromPlanOutputData data);
    void prepareProgramFailView(String message);
}

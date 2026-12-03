package interface_adapter.dgx;

import use_case.add_program_to_plan.AddProgramToPlanInputBoundary;
import use_case.add_program_to_plan.AddProgramToPlanInputData;

import java.util.Objects;
import java.util.UUID;

public final class AddProgramToPlanController {
    private final AddProgramToPlanInputBoundary interactor;

    public AddProgramToPlanController(AddProgramToPlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void execute(UUID planId, String programCode) {
        interactor.execute(new AddProgramToPlanInputData(planId, programCode));
    }
}

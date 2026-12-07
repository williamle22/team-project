package interface_adapter.dgx;

import org.junit.jupiter.api.Test;
import use_case.add_term_to_plan.AddTermToPlanInputData;
import entity.term.Season;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanControllerTermActionsTest {
    private final List<AddTermToPlanInputData> inputs = new ArrayList<>();
    private final PlanController controller = new PlanController(input -> { }, inputs::add, input -> { },
            input -> { }, input -> { }, input -> { }, input -> { });

    @Test
    void sendsInputForPlanIdArgument() {
        UUID planId = UUID.randomUUID();
        controller.addTerm(planId, Season.SUMMER.name(), 2027);

        assertEquals(List.of(new AddTermToPlanInputData(planId, Season.SUMMER.name(), 2027)), inputs);
    }
}

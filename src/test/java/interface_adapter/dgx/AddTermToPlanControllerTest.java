package interface_adapter.dgx;

import org.junit.jupiter.api.Test;
import use_case.add_term_to_plan.AddTermToPlanInputData;
import entity.term.Season;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddTermToPlanControllerTest {
    private final List<AddTermToPlanInputData> inputs = new ArrayList<>();
    private final AddTermToPlanController controller = new AddTermToPlanController(inputs::add);

    @Test
    void sendsInputForPlanIdArgument() {
        UUID planId = UUID.randomUUID();
        controller.execute(planId, Season.SUMMER, 2027);

        assertEquals(List.of(new AddTermToPlanInputData(planId, Season.SUMMER, 2027)), inputs);
    }
}

package interface_adapter.dgx;

import org.junit.jupiter.api.Test;
import use_case.add_term_to_plan.AddTermToPlanInputData;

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
        controller.execute(planId);

        assertEquals(List.of(new AddTermToPlanInputData(planId)), inputs);
    }
}

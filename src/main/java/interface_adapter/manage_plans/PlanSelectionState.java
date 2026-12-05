package interface_adapter.manage_plans;

import java.util.List;
import java.util.UUID;

/** Plans and current selection shown by the planner selector. */
public final class PlanSelectionState {
    private final List<PlanOption> plans;
    private final UUID selectedPlanId;
    private final String message;

    /** Creates a plan selection state. */
    public PlanSelectionState(List<PlanOption> plans, UUID selectedPlanId, String message) {
        this.plans = List.copyOf(plans);
        this.selectedPlanId = selectedPlanId;
        this.message = message;
    }

    public List<PlanOption> getPlans() {
        return plans;
    }

    public UUID getSelectedPlanId() {
        return selectedPlanId;
    }

    public String getMessage() {
        return message;
    }
}

package interface_adapter.manage_plans;

import entity.degree.DegreeType;
import java.util.Objects;
import java.util.UUID;

import use_case.create_plan.CreatePlanInputBoundary;
import use_case.create_plan.CreatePlanInputData;
import use_case.duplicate_plan.DuplicatePlanInputBoundary;
import use_case.duplicate_plan.DuplicatePlanInputData;
import use_case.list_plans.ListPlansInputBoundary;
import use_case.select_plan.SelectPlanInputBoundary;
import use_case.select_plan.SelectPlanInputData;

/** Starts plan listing and creation actions from the view. */
public final class PlanSelectionController {
    private final ListPlansInputBoundary listPlans;
    private final CreatePlanInputBoundary createPlan;
    private final SelectPlanInputBoundary selectPlan;
    private final DuplicatePlanInputBoundary duplicatePlan;

    public PlanSelectionController(ListPlansInputBoundary listPlans, CreatePlanInputBoundary createPlan,
                                   SelectPlanInputBoundary selectPlan,
                                   DuplicatePlanInputBoundary duplicatePlan) {
        this.listPlans = Objects.requireNonNull(listPlans, "listPlans");
        this.createPlan = Objects.requireNonNull(createPlan, "createPlan");
        this.selectPlan = Objects.requireNonNull(selectPlan, "selectPlan");
        this.duplicatePlan = Objects.requireNonNull(duplicatePlan, "duplicatePlan");
    }

    public void load() { listPlans.execute(); }
    public void create(String name, DegreeType degree) {
        createPlan.execute(new CreatePlanInputData(name, degree));
    }
    public void select(UUID planId) { selectPlan.execute(new SelectPlanInputData(planId)); }
    public void duplicate(UUID sourcePlanId, String name) {
        duplicatePlan.execute(new DuplicatePlanInputData(sourcePlanId, name));
    }
}

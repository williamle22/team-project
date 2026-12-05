package interface_adapter.manage_plans;

import entity.degree.DegreeType;
import java.util.Objects;
import java.util.UUID;
import use_case.create_plan.CreatePlanInputBoundary;
import use_case.create_plan.CreatePlanInputData;
import use_case.delete_plan.DeletePlanInputBoundary;
import use_case.delete_plan.DeletePlanInputData;
import use_case.duplicate_plan.DuplicatePlanInputBoundary;
import use_case.duplicate_plan.DuplicatePlanInputData;
import use_case.list_plans.ListPlansInputBoundary;
import use_case.rename_plan.RenamePlanInputBoundary;
import use_case.rename_plan.RenamePlanInputData;
import use_case.select_plan.SelectPlanInputBoundary;
import use_case.select_plan.SelectPlanInputData;

/** Starts plan listing and creation actions from the view. */
public final class PlanSelectionController {
    private final ListPlansInputBoundary listPlans;
    private final CreatePlanInputBoundary createPlan;
    private final SelectPlanInputBoundary selectPlan;
    private final DuplicatePlanInputBoundary duplicatePlan;
    private final RenamePlanInputBoundary renamePlan;
    private final DeletePlanInputBoundary deletePlan;

    /** Creates a plan selection controller. */
    public PlanSelectionController(ListPlansInputBoundary listPlans, CreatePlanInputBoundary createPlan,
            SelectPlanInputBoundary selectPlan, DuplicatePlanInputBoundary duplicatePlan,
            RenamePlanInputBoundary renamePlan, DeletePlanInputBoundary deletePlan) {
        this.listPlans = Objects.requireNonNull(listPlans, "listPlans");
        this.createPlan = Objects.requireNonNull(createPlan, "createPlan");
        this.selectPlan = Objects.requireNonNull(selectPlan, "selectPlan");
        this.duplicatePlan = Objects.requireNonNull(duplicatePlan, "duplicatePlan");
        this.renamePlan = Objects.requireNonNull(renamePlan, "renamePlan");
        this.deletePlan = Objects.requireNonNull(deletePlan, "deletePlan");
    }

    /** Loads the available plans. */
    public void load() {
        listPlans.execute();
    }

    /** Creates a plan with the supplied settings. */
    public void create(String name, DegreeType degree) {
        createPlan.execute(new CreatePlanInputData(name, degree));
    }

    /** Selects the requested plan. */
    public void select(UUID planId) {
        selectPlan.execute(new SelectPlanInputData(planId));
    }

    /** Duplicates the source plan. */
    public void duplicate(UUID sourcePlanId, String name) {
        duplicatePlan.execute(new DuplicatePlanInputData(sourcePlanId, name));
    }

    /** Renames the selected plan. */
    public void rename(UUID planId, String name) {
        renamePlan.execute(new RenamePlanInputData(planId, name));
    }

    /** Deletes the selected plan. */
    public void delete(UUID planId) {
        deletePlan.execute(new DeletePlanInputData(planId));
    }
}

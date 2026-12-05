package use_case.list_plans;

import java.util.Objects;
import use_case.PlanRepository;
import use_case.PlanSummary;

/** Reads all available plans. */
public final class ListPlansInteractor implements ListPlansInputBoundary {
    private final PlanRepository plans;
    private final ListPlansOutputBoundary presenter;

    /** Creates a list plans interactor. */
    public ListPlansInteractor(PlanRepository plans, ListPlansOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute() {
        java.util.List<PlanSummary> available = plans.listPlans();
        presenter.present(available, available.isEmpty() ? null : available.get(0).getId());
    }
}

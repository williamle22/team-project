package app;

import data_access.catalog.FileCatalogCache;
import data_access.catalog.HttpCatalogDownloader;
import data_access.catalog.LiveCatalogRepository;
import data_access.catalog.SqliteCatalogLoader;
import data_access.course_eval.SqliteCourseEvalReader;
import data_access.plan.InMemoryPlanRepository;
import entity.evaluation.EligibilityEvaluator;
import entity.plan.CreditWeights;
import entity.plan.GpaCalculator;
import entity.plan.Plan;
import interface_adapter.check_eligibility.CheckEligibilityController;
import interface_adapter.check_eligibility.CheckEligibilityPresenter;
import interface_adapter.check_eligibility.EligibilityViewModel;
import interface_adapter.dgx.AcademicPlannerPresenter;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.AddCourseToPlanController;
import interface_adapter.dgx.AddTermToPlanController;
import interface_adapter.search_courses.SearchCoursesController;
import interface_adapter.search_courses.SearchCoursesPresenter;
import interface_adapter.search_courses.SearchCoursesViewModel;
import interface_adapter.sync_catalog.SyncCatalogController;
import interface_adapter.sync_catalog.SyncCatalogPresenter;
import interface_adapter.sync_catalog.SyncCatalogViewModel;
import interface_adapter.view_course_details.ViewCourseDetailsController;
import interface_adapter.view_course_details.ViewCourseDetailsPresenter;
import interface_adapter.view_course_details.ViewCourseDetailsViewModel;
import interface_adapter.view_course_evals.ViewCourseEvalsController;
import interface_adapter.view_course_evals.ViewCourseEvalsPresenter;
import interface_adapter.view_course_evals.ViewCourseEvalsViewModel;
import use_case.view_course_details.ViewCourseDetailsInteractor;
import java.awt.BorderLayout;
import java.time.Clock;
import javax.swing.JFrame;
import javax.swing.JPanel;
import use_case.CurrentAcademicYear;
import use_case.PlanReader;
import use_case.SnapshotFactory;
import use_case.TermRow;
import use_case.add_course_to_plan.AddCourseToPlanInputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanInteractor;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_term_to_plan.AddTermToPlanInputBoundary;
import use_case.add_term_to_plan.AddTermToPlanInteractor;
import use_case.check_eligibility.CheckEligibilityInteractor;
import use_case.search_courses.SearchCoursesInteractor;
import use_case.sync_catalog.SyncCatalogInputBoundary;
import use_case.sync_catalog.SyncCatalogInteractor;
import use_case.TermRow;
import use_case.view_course_evals.ViewCourseEvalsInteractor;
import view.CatalogStatusBar;
import view.SearchPanel;
import view.dgx.AcademicPlannerPanel;
import view.dgx.DgxPane;
import view.SearchPanel;
import view.CourseDetailsPanel;
import view.eligibility.EligibilityView;
import view.CourseEvalsPanel;

/**
 * Builds the main window. Each {@code add} method connects one use case and its view. Pass {@code catalog} to every use
 * case that reads the catalog, so they all see the synced data.
 */
public final class AppBuilder {
    private final AppConfig config = AppConfig.load();
    private final LiveCatalogRepository catalog = new LiveCatalogRepository();
    private final InMemoryPlanRepository plans = new InMemoryPlanRepository();
    // CENTER is free for main views (CardLayout + ViewManagerModel)
    private final JPanel root = new JPanel(new BorderLayout());
    private final SyncCatalogViewModel syncCatalogViewModel = new SyncCatalogViewModel();

    private SyncCatalogController syncCatalogController;
    private SearchPanel searchPanel;
    private CheckEligibilityController checkEligibilityController;
    private EligibilityView eligibilityView;

    private ViewCourseDetailsController courseDetailsController;
    private CourseDetailsPanel courseDetailsPanel;

    /**
     * Adds Use Case 1 (Sync Catalog), with its status bar at the bottom of the window. After the window shows, call
     * {@link #startCatalogSync()}.
     */
    public AppBuilder addCatalogSync() {
        SyncCatalogPresenter presenter = new SyncCatalogPresenter(syncCatalogViewModel);
        SyncCatalogInputBoundary interactor = new SyncCatalogInteractor(
                new HttpCatalogDownloader(config.dgxUrl(), config.dataDirectory()),
                new FileCatalogCache(config.dataDirectory(), new SqliteCatalogLoader()),
                catalog, presenter);

        syncCatalogController = new SyncCatalogController(interactor, presenter);

        root.add(new CatalogStatusBar(syncCatalogViewModel, syncCatalogController), BorderLayout.SOUTH);

        return this;
    }

    /** Adds the course search panel for Use Case 2. When a catalog sync finishes, the panel refreshes. */
    public AppBuilder addSearch() {
        SearchCoursesViewModel viewModel = new SearchCoursesViewModel();
        SearchCoursesPresenter presenter = new SearchCoursesPresenter(viewModel);
        SearchCoursesInteractor interactor = new SearchCoursesInteractor(catalog, presenter);
        SearchCoursesController controller = new SearchCoursesController(interactor);
        SearchPanel panel = new SearchPanel(viewModel, controller);
        searchPanel = panel;
        searchPanel = new SearchPanel(viewModel, controller);

        syncCatalogViewModel.addPropertyChangeListener(e -> {
            if (!syncCatalogViewModel.getState().isLoading()) {
                searchPanel.refresh();
            }
        });

        return this;
    }

    /** Sets up Use Case 8 (Check Eligibility), which reads plans from {@code plans}. */
    public AppBuilder addEligibility(PlanReader plans) {
        EligibilityViewModel viewModel = new EligibilityViewModel();
        CheckEligibilityInteractor interactor = new CheckEligibilityInteractor(plans, catalog,
                new SnapshotFactory(catalog, new GpaCalculator(CreditWeights.FROM_CODE)),
                new CurrentAcademicYear(Clock.systemDefaultZone()), new EligibilityEvaluator(),
                new CheckEligibilityPresenter(viewModel));

        checkEligibilityController = new CheckEligibilityController(interactor);
        eligibilityView = new EligibilityView(viewModel);

        return this;
    }

    /** Connects Use Case 3, selecting a search result shows that course's details.*/
    public AppBuilder addCourseDetails() {
        ViewCourseDetailsViewModel viewModel = new ViewCourseDetailsViewModel();
        courseDetailsController = new ViewCourseDetailsController(
                new ViewCourseDetailsInteractor(catalog, new ViewCourseDetailsPresenter(viewModel)));
        courseDetailsPanel = new CourseDetailsPanel(viewModel);

        searchPanel.setOnCourseSelected(code -> courseDetailsController.execute(code));

        root.add(courseDetailsPanel, BorderLayout.EAST);
        return this;
    }

    /** Connects Use Case 4: the Evaluations button in the details panel opens the evaluations in a dialog. */
    public AppBuilder addCourseEvals() {
        ViewCourseEvalsViewModel viewModel = new ViewCourseEvalsViewModel();
        ViewCourseEvalsController controller = new ViewCourseEvalsController(new ViewCourseEvalsInteractor(
                new SqliteCourseEvalReader(config.dataDirectory().resolve("dgx.db")),
                new ViewCourseEvalsPresenter(viewModel)));

        JDialog dialog = new JDialog((Frame) null, "Course evaluations");
        dialog.add(new CourseEvalsPanel(viewModel));
        dialog.setSize(800, 600);

        courseDetailsPanel.setOnShowEvaluations(code -> {
            controller.execute(code);
            dialog.setVisible(true);
        });
        return this;
    }

    public AppBuilder addDgxPane() {
        AcademicPlannerViewModel academicPlannerViewModel = new AcademicPlannerViewModel();
        Plan plan = TemporaryPlanStub.createAndSave(plans);

        AcademicPlannerPresenter plannerPresenter = new AcademicPlannerPresenter(academicPlannerViewModel,
                new AddCourseToPlanOutputData(TermRow.fromPlan(plan), "Drag courses into term rows to add them to your planner!"));
        DgxPane dgxPane = getDgxPane(plannerPresenter, plan, academicPlannerViewModel);

        root.add(dgxPane, BorderLayout.CENTER);

        return this;
    }

    private DgxPane getDgxPane(AcademicPlannerPresenter plannerPresenter, Plan plan, AcademicPlannerViewModel academicPlannerViewModel) {
        AddCourseToPlanInputBoundary addCourseInteractor = new AddCourseToPlanInteractor(
                plans, catalog, plannerPresenter);
        AddCourseToPlanController addCourseController =
                new AddCourseToPlanController(addCourseInteractor);
        AddTermToPlanInputBoundary addTermInteractor =
                new AddTermToPlanInteractor(plans, plannerPresenter);
        AddTermToPlanController addTermController = new AddTermToPlanController(addTermInteractor);

        return new DgxPane(
                searchPanel,
                new AcademicPlannerPanel(plan.getId(), academicPlannerViewModel, addCourseController, addTermController)
        );
    }

    /** Returns the main window. The caller makes it visible. */
    public JFrame build() {
        JFrame frame = new JFrame("Degree Explorer");

        frame.setContentPane(root);
        frame.setSize(1000, 700);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        return frame;
    }

    /**
     * Starts UC1 in the background. Call it after the window is visible, so the status bar can show progress.
     */
    public void startCatalogSync() {
        syncCatalogController.execute();
    }
}

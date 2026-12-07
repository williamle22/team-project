package app;

import data_access.catalog.FileCatalogCache;
import data_access.catalog.HttpCatalogDownloader;
import data_access.catalog.LiveCatalogRepository;
import data_access.catalog.SqliteCatalogLoader;
import data_access.course_eval.SqliteCourseEvalReader;
import data_access.degree.ResourceDegreeRepository;
import data_access.plan.JsonPlanRepository;
import data_access.timetable.EasiTimetableClient;
import data_access.timetable.TtbJsonMapper;
import entity.evaluation.EligibilityEvaluator;
import entity.plan.CreditWeights;
import entity.plan.GpaCalculator;
import entity.plan.Plan;
import interface_adapter.build_timetable.BuildTimetableController;
import interface_adapter.build_timetable.BuildTimetablePresenter;
import interface_adapter.build_timetable.TimetableViewModel;
import interface_adapter.check_eligibility.CheckEligibilityController;
import interface_adapter.check_eligibility.CheckEligibilityPresenter;
import interface_adapter.check_eligibility.EligibilityViewModel;
import interface_adapter.check_graduation.CheckGraduationController;
import interface_adapter.check_graduation.CheckGraduationPresenter;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.dgx.AcademicPlannerPresenter;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerProgram;
import interface_adapter.manage_plans.PlanSelectionController;
import interface_adapter.manage_plans.PlanSelectionPresenter;
import interface_adapter.manage_plans.PlanSelectionViewModel;
import interface_adapter.search_courses.SearchCoursesController;
import interface_adapter.search_courses.SearchCoursesPresenter;
import interface_adapter.search_courses.SearchCoursesViewModel;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsPresenter;
import interface_adapter.search_programs.SearchProgramsViewModel;
import interface_adapter.sync_catalog.SyncCatalogController;
import interface_adapter.sync_catalog.SyncCatalogPresenter;
import interface_adapter.sync_catalog.SyncCatalogViewModel;
import interface_adapter.view_course_details.ViewCourseDetailsController;
import interface_adapter.view_course_details.ViewCourseDetailsPresenter;
import interface_adapter.view_course_details.ViewCourseDetailsViewModel;
import interface_adapter.view_course_evals.ViewCourseEvalsController;
import interface_adapter.view_course_evals.ViewCourseEvalsPresenter;
import interface_adapter.view_course_evals.ViewCourseEvalsViewModel;
import use_case.build_timetable.BuildTimetableInteractor;
import use_case.view_course_details.ViewCourseDetailsInteractor;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Window;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import use_case.CurrentAcademicYear;
import use_case.PlanRepository;
import use_case.ProgramRow;
import use_case.SnapshotFactory;
import use_case.TermRow;
import use_case.add_course_to_plan.AddCourseToPlanInputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanInteractor;
import use_case.add_course_to_plan.AddCourseToPlanOutputData;
import use_case.add_program_to_plan.AddProgramToPlanInputBoundary;
import use_case.add_program_to_plan.AddProgramToPlanInteractor;
import use_case.add_term_to_plan.AddTermToPlanInputBoundary;
import use_case.add_term_to_plan.AddTermToPlanInteractor;
import use_case.check_eligibility.CheckEligibilityInteractor;
import use_case.check_graduation.CheckGraduationInteractor;
import use_case.create_plan.CreatePlanInteractor;
import use_case.delete_plan.DeletePlanInteractor;
import use_case.duplicate_plan.DuplicatePlanInteractor;
import use_case.list_plans.ListPlansInteractor;
import use_case.remove_course_from_plan.RemoveCourseFromPlanInputBoundary;
import use_case.remove_course_from_plan.RemoveCourseFromPlanInteractor;
import use_case.remove_program_from_plan.RemoveProgramFromPlanInputBoundary;
import use_case.remove_program_from_plan.RemoveProgramFromPlanInteractor;
import use_case.remove_term_from_plan.RemoveTermInputBoundary;
import use_case.remove_term_from_plan.RemoveTermInteractor;
import use_case.rename_plan.RenamePlanInteractor;
import use_case.search_courses.SearchCoursesInteractor;
import use_case.search_programs.SearchProgramsInteractor;
import use_case.select_plan.SelectPlanInteractor;
import use_case.sync_catalog.SyncCatalogInputBoundary;
import use_case.sync_catalog.SyncCatalogInteractor;
import use_case.view_course_evals.ViewCourseEvalsInteractor;
import use_case.update_program_status.UpdateProgramStatusInputBoundary;
import use_case.update_program_status.UpdateProgramStatusInteractor;
import view.CatalogStatusBar;
import view.CourseFocus;
import view.ProportionalSplitPane;
import view.SearchPanel;
import view.dgx.AcademicPlannerPanel;
import view.dgx.DgxPane;
import view.dgx.PlannerWorkspacePanel;
import view.CourseDetailsPanel;
import view.eligibility.EligibilityView;
import view.CourseEvalsPanel;
import interface_adapter.import_export_plans.ImportExportPlansController;
import interface_adapter.import_export_plans.ImportExportPlansPresenter;
import interface_adapter.import_export_plans.ImportExportPlansViewModel;
import interface_adapter.record_grades.GradesViewModel;
import interface_adapter.record_grades.RecordGradesController;
import interface_adapter.record_grades.RecordGradesPresenter;
import use_case.import_export_plans.ImportExportPlansInteractor;
import use_case.record_grades.RecordGradesInteractor;
import view.GradesPanel;
import view.plan.ImportExportButtons;
import data_access.plan.JsonPlanFiles;
import data_access.plan.PlanJsonMapper;
import view.timetable.TimetableView;

/**
 * Builds the main window. Each {@code add} method connects one use case and its view. Pass {@code catalog} to every use
 * case that reads the catalog, so they all see the synced data.
 */
public final class AppBuilder {
    private final AppConfig config = AppConfig.load();
    private final LiveCatalogRepository catalog = new LiveCatalogRepository();
    private final PlanRepository plans = new JsonPlanRepository(config.dataDirectory().resolve("plans.json"));
    // CENTER is free for main views (CardLayout + ViewManagerModel)
    private final JPanel root = new JPanel(new BorderLayout()) {
        @Override
        public void doLayout() {
            super.doLayout();
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                Insets insets = window.getInsets();
                Dimension min = getMinimumSize();
                window.setMinimumSize(new Dimension(min.width + insets.left + insets.right,
                        min.height + insets.top + insets.bottom));
            }
        }
    };
    private Runnable refreshCurrentPrograms = () -> {};
    private Runnable refreshEligibility = () -> {};
    private final CourseFocus courseFocus = new CourseFocus(code -> {
        if (this.courseDetailsController != null) {
            this.courseDetailsController.execute(code);
        }
    }, () -> {
        if (this.courseDetailsPanel != null) {
            this.courseDetailsPanel.clear();
        }
    });
    private PlannerWorkspacePanel plannerWorkspace;
    private final SyncCatalogViewModel syncCatalogViewModel = new SyncCatalogViewModel();

    private SyncCatalogController syncCatalogController;
    private SearchPanel searchPanel;
    private CheckEligibilityController checkEligibilityController;
    private EligibilityView eligibilityView;

    private ViewCourseDetailsController courseDetailsController;
    private CourseDetailsPanel courseDetailsPanel;

    private PlanSelectionController planSelectionController;
    private UUID currentPlanId;
    private RecordGradesController gradesController;
    private GradesPanel gradesPanel;
    private TimetableView timetableView;

    /**
     * Adds Use Case 1 (Sync Catalog), with its status bar at the bottom of the window. After the window shows, call
     * {@link #startCatalogSync()}.
     */
    public AppBuilder addCatalogSync() {
        SyncCatalogPresenter presenter = new SyncCatalogPresenter(syncCatalogViewModel);
        SyncCatalogInputBoundary interactor =
                new SyncCatalogInteractor(new HttpCatalogDownloader(config.dgxUrl(), config.dataDirectory()),
                        new FileCatalogCache(config.dataDirectory(), new SqliteCatalogLoader()), catalog, presenter);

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
        searchPanel = new SearchPanel(viewModel, controller);

        syncCatalogViewModel.addPropertyChangeListener(e -> {
            if (!syncCatalogViewModel.getState().isLoading()) {
                searchPanel.refresh();
            }
        });

        return this;
    }

    /** Sets up Use Case 8 (Check Eligibility). */
    public AppBuilder addEligibility() {
        EligibilityViewModel viewModel = new EligibilityViewModel();
        CheckEligibilityInteractor interactor = new CheckEligibilityInteractor(plans, catalog,
                new SnapshotFactory(catalog, new GpaCalculator(CreditWeights.FROM_CODE)),
                new CurrentAcademicYear(Clock.systemDefaultZone()), new EligibilityEvaluator(),
                new CheckEligibilityPresenter(viewModel));

        checkEligibilityController = new CheckEligibilityController(interactor);
        eligibilityView = new EligibilityView(viewModel);
        eligibilityView.addChangeListener(() -> refreshEligibility.run());

        syncCatalogViewModel.addPropertyChangeListener(e -> {
            if (!syncCatalogViewModel.getState().isLoading()) {
                SwingUtilities.invokeLater(() -> {
                    if (currentPlanId != null) {
                        checkEligibilityController.execute(currentPlanId);
                    }
                });
            }
        });

        return this;
    }

    /** Connects Use Case 3, selecting a search result shows that course's details.*/
    public AppBuilder addCourseDetails() {
        ViewCourseDetailsViewModel viewModel = new ViewCourseDetailsViewModel();
        courseDetailsController = new ViewCourseDetailsController(
                new ViewCourseDetailsInteractor(catalog, new ViewCourseDetailsPresenter(viewModel)));
        courseDetailsPanel = new CourseDetailsPanel(viewModel);

        searchPanel.setOnCourseSelected(
                code -> courseFocus.activate(searchPanel, code, code, searchPanel::clearSelection));
        courseFocus.setPicker(searchPanel::showCourse);
        courseFocus.ignore(courseDetailsPanel);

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

    /** Adds Use Case 9 (Record Grades), shown as the Grades tab */
    public AppBuilder addGrades() {
        GradesViewModel viewModel = new GradesViewModel();
        gradesController = new RecordGradesController(new RecordGradesInteractor(plans,
                new GpaCalculator(CreditWeights.FROM_CODE), new CurrentAcademicYear(Clock.systemDefaultZone()),
                new RecordGradesPresenter(viewModel)));

        viewModel.addPropertyChangeListener(e -> {
            UUID planId = viewModel.getState().getPlanId();
            if (planId != null && checkEligibilityController != null) {
                checkEligibilityController.execute(planId);
            }
        });
        gradesPanel = new GradesPanel(viewModel, gradesController);
        gradesPanel.setCourseFocus(courseFocus);
        return this;
    }

    /** Adds Use Case 11 (Build Timetable), shown as the Timetable tab. */
    public AppBuilder addTimetable() {
        TimetableViewModel viewModel = new TimetableViewModel();
        BuildTimetablePresenter presenter = new BuildTimetablePresenter(viewModel);
        BuildTimetableController controller = new BuildTimetableController(
                new BuildTimetableInteractor(plans, new EasiTimetableClient(config.ttbUrl(), new TtbJsonMapper()),
                        new CurrentAcademicYear(Clock.systemDefaultZone()), presenter),
                presenter);
        timetableView = new TimetableView(viewModel, controller);
        timetableView.setCourseFocus(courseFocus);
        return this;
    }

    /** Updates the plan view. */
    public AppBuilder addDgxPane() {
        PlanSelectionViewModel planSelectionViewModel = new PlanSelectionViewModel();
        PlanSelectionPresenter planSelectionPresenter = new PlanSelectionPresenter(planSelectionViewModel);
        planSelectionController =
                new PlanSelectionController(new ListPlansInteractor(plans, planSelectionPresenter),
                        new CreatePlanInteractor(plans, planSelectionPresenter),
                        new SelectPlanInteractor(plans, planSelectionPresenter),
                        new DuplicatePlanInteractor(plans, planSelectionPresenter),
                        new RenamePlanInteractor(plans, planSelectionPresenter),
                        new DeletePlanInteractor(plans, planSelectionPresenter));
        plannerWorkspace = new PlannerWorkspacePanel(planSelectionViewModel, planSelectionController);
        plannerWorkspace.setPlanSelectedAction(this::showPlan);
        planSelectionController.load();

        syncCatalogViewModel.addPropertyChangeListener(e -> {
            if (!syncCatalogViewModel.getState().isLoading()) {
                refreshCurrentPrograms.run();
            }
        });
        return this;
    }

    /** Adds Use Case 7 (Import and Export Plans) */
    public AppBuilder addImportExport() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansController controller = new ImportExportPlansController(
                new ImportExportPlansInteractor(plans, new JsonPlanFiles(new PlanJsonMapper()),
                        new ImportExportPlansPresenter(viewModel)));

        viewModel.addPropertyChangeListener(e -> {
            UUID imported = viewModel.getState().getImportedPlanId();
            if (imported != null) {
                planSelectionController.load();
                planSelectionController.select(imported);
            }
        });

        plannerWorkspace.addToToolbar(new ImportExportButtons(controller, viewModel,
                () -> currentPlanId,
                () -> currentPlanId == null ? "plan"
                        : plans.findPlan(currentPlanId).map(Plan::getName).orElse("plan")));
        return this;
    }

    private void showPlan(UUID planId) {
        Plan plan = plans.findPlan(planId).orElse(null);
        if (plan == null) {
            return;
        }
        List<PlannerProgram> initialPrograms =
                ProgramRow.fromPlan(plan, catalog)
                        .stream()
                        .map(program -> new PlannerProgram(program.getCode(), program.getName(), program.getStatus()))
                        .collect(Collectors.toList());
        AcademicPlannerViewModel academicPlannerViewModel = new AcademicPlannerViewModel(initialPrograms);
        currentPlanId = planId;
        academicPlannerViewModel.addPropertyChangeListener(e -> gradesController.show(planId));
        gradesController.show(planId);
        AcademicPlannerPresenter plannerPresenter = new AcademicPlannerPresenter(academicPlannerViewModel,
                new AddCourseToPlanOutputData(
                        TermRow.fromPlan(plan), "Drag courses into term rows to add them to your planner!"));

        refreshCurrentPrograms = ()
                -> plannerPresenter.presentPrograms(
                        ProgramRow.fromPlan(plans.findPlan(plan.getId()).orElse(plan), catalog), "");
        DgxPane dgxPane = getDgxPane(plannerPresenter, plan, academicPlannerViewModel);
        plannerWorkspace.setWorkspace(dgxPane);
    }

    private DgxPane getDgxPane(
            AcademicPlannerPresenter plannerPresenter, Plan plan, AcademicPlannerViewModel academicPlannerViewModel) {
        AddCourseToPlanInputBoundary addCourseInteractor =
                new AddCourseToPlanInteractor(plans, catalog, plannerPresenter);
        AddTermToPlanInputBoundary addTermInteractor = new AddTermToPlanInteractor(plans, plannerPresenter);
        RemoveTermInputBoundary removeTermInteractor = new RemoveTermInteractor(plans, plannerPresenter);

        SearchProgramsViewModel searchProgramsViewModel = new SearchProgramsViewModel();
        SearchProgramsPresenter searchProgramsPresenter = new SearchProgramsPresenter(searchProgramsViewModel);
        SearchProgramsController searchProgramsController =
                new SearchProgramsController(new SearchProgramsInteractor(catalog, searchProgramsPresenter));
        AddProgramToPlanInputBoundary addProgramInteractor =
                new AddProgramToPlanInteractor(plans, catalog, plannerPresenter);
        RemoveProgramFromPlanInputBoundary removeProgramInteractor =
                new RemoveProgramFromPlanInteractor(plans, catalog, plannerPresenter);
        UpdateProgramStatusInputBoundary updateProgramStatusInteractor =
                new UpdateProgramStatusInteractor(plans, catalog, plannerPresenter);
        RemoveCourseFromPlanInputBoundary removeCourseInteractor =
                new RemoveCourseFromPlanInteractor(plans, plannerPresenter);
        PlanController planController = new PlanController(addCourseInteractor, addTermInteractor, removeTermInteractor,
                addProgramInteractor, removeProgramInteractor, updateProgramStatusInteractor, removeCourseInteractor);

        GraduationViewModel graduationViewModel = new GraduationViewModel();
        CheckGraduationPresenter graduationPresenter = new CheckGraduationPresenter(graduationViewModel);
        CheckGraduationController graduationController = new CheckGraduationController(
                new CheckGraduationInteractor(plans, catalog, new ResourceDegreeRepository(),
                        new SnapshotFactory(catalog, new GpaCalculator(CreditWeights.FROM_CODE)), graduationPresenter));

        AcademicPlannerPanel academicPlannerPanel = new AcademicPlannerPanel(plan.getId(),
                plan.getDegree().orElseThrow(() -> new IllegalStateException("The temporary plan has no degree.")),
                academicPlannerViewModel, planController, searchProgramsViewModel, searchProgramsController,
                graduationViewModel, graduationController, eligibilityView, courseFocus);
        refreshEligibility = academicPlannerPanel::showEligibility;
        return new DgxPane(plan.getId(), searchPanel, academicPlannerPanel, gradesPanel, timetableView);
    }

    /** Returns the main window. The caller makes it visible. */
    public JFrame build() {
        JFrame frame = new JFrame("Degree Explorer");

        root.add(new ProportionalSplitPane(plannerWorkspace, courseDetailsPanel, 0.75), BorderLayout.CENTER);

        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        frame.setContentPane(root);
        frame.setSize(Math.min(1440, screen.width), Math.min(900, screen.height));

        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        courseFocus.install();

        return frame;
    }

    /**
     * Starts UC1 in the background. Call it after the window is visible, so the status bar can show progress.
     */
    public void startCatalogSync() {
        syncCatalogController.execute();
    }
}

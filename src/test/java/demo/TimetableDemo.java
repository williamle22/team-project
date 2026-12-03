package demo;

import app.AppConfig;
import com.formdev.flatlaf.FlatLightLaf;
import data_access.plan.InMemoryPlanRepository;
import data_access.timetable.EasiTimetableClient;
import data_access.timetable.TtbJsonMapper;
import entity.catalog.Section;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.timetable.ActivityType;
import entity.timetable.TimetableChoice;
import interface_adapter.build_timetable.BuildTimetableController;
import interface_adapter.build_timetable.BuildTimetablePresenter;
import interface_adapter.build_timetable.TimetableViewModel;
import use_case.CurrentAcademicYear;
import use_case.build_timetable.BuildTimetableInteractor;
import view.timetable.TimetableView;

import javax.swing.*;
import java.awt.*;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class TimetableDemo {
    private static final Placement FALL_2025 = Placement.fallWinter(2025, Section.F);
    private static final Placement FALL_2026 = Placement.fallWinter(2026, Section.F);
    private static final Placement WINTER_2027 = Placement.fallWinter(2026, Section.S);
    private static final Placement FULL_YEAR_2026 = Placement.fallWinter(2026, Section.Y);
    private static final Placement FALL_2027 = Placement.fallWinter(2027, Section.F);

    private final InMemoryPlanRepository plans = new InMemoryPlanRepository();
    private final Map<String, UUID> scenarios = new LinkedHashMap<>();
    private final JComboBox<String> scenario = new JComboBox<>();
    private final TimetableView view;
    private final JPanel panel = new JPanel(new BorderLayout());

    private TimetableDemo() {
        TimetableViewModel viewModel = new TimetableViewModel();
        BuildTimetablePresenter presenter = new BuildTimetablePresenter(viewModel);
        BuildTimetableInteractor interactor = new BuildTimetableInteractor(plans,
                new EasiTimetableClient(AppConfig.load().ttbUrl(), new TtbJsonMapper()),
                new CurrentAcademicYear(Clock.systemDefaultZone()), presenter);
        view = new TimetableView(viewModel, new BuildTimetableController(interactor, presenter));

        save("First year", firstYear());
        save("Complete schedule", completeSchedule());
        save("Clashes in both terms", clashesInBothTerms());
        save("Winter only, with a clash", winterOnly());
        save("Evening and asynchronous", eveningAndAsynchronous());
        save("Same course twice in one year", sameCourseTwice());
        save("Not offered and stale choices", problems());
        save("Nothing this year", nothingThisYear());

        for (String name : scenarios.keySet()) {
            scenario.addItem(name);
        }
        scenario.addActionListener(e -> openSelected());

        JButton reload = new JButton("Reload");
        reload.addActionListener(e -> openSelected());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        controls.add(new JLabel("Plan:"));
        controls.add(scenario);
        controls.add(reload);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(view, BorderLayout.CENTER);
        openSelected();
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Degree Explorer: Build Timetable demo");
            frame.setContentPane(new TimetableDemo().panel);
            frame.setSize(1200, 760);
            frame.setLocationRelativeTo(null);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }

    private void openSelected() {
        view.open(scenarios.get((String) scenario.getSelectedItem()));
    }

    private void save(String name, Plan plan) {
        plans.save(plan);
        scenarios.put(name, plan.getId());
    }

    private static Plan plan(String name) {
        Plan p = Plan.create(name);
        for (int year = 2025; year <= 2027; year++) {
            p.addTerm(AcademicTerm.fall(year));
            p.addTerm(AcademicTerm.winter(year + 1));
            p.addTerm(AcademicTerm.summer(year + 1));
        }
        return p;
    }

    private static void add(Plan p, String code, Placement placement, String... chosen) {
        PlannedCourse c = p.addCourse(code, placement);
        TimetableChoice choice = TimetableChoice.empty();
        for (String activity : chosen) {
            choice = choice.with(ActivityType.fromString(activity.substring(0, 3)), activity);
        }
        if (chosen.length > 0) {
            p.replaceCourse(c.withTimetable(choice));
        }
    }

    private static Plan firstYear() {
        Plan p = plan("First year");
        add(p, "CSC108H1", FALL_2025);
        add(p, "CSC110Y1", FALL_2026, "LEC0101", "TUT0101");
        add(p, "MAT135H1", FALL_2026, "LEC0301", "TUT0101");
        add(p, "CHM135H1", FALL_2026, "LEC0201", "TUT0301");
        add(p, "PSY100H1", FALL_2026, "LEC0101");
        add(p, "ANT100Y1", FULL_YEAR_2026, "LEC0101");
        add(p, "CSC111H1", WINTER_2027, "LEC0101", "TUT0101");
        add(p, "MAT136H1", WINTER_2027, "LEC0601", "TUT0401");
        add(p, "CHM136H1", WINTER_2027, "LEC0201", "TUT0301", "PRA0101");
        add(p, "STA130H1", WINTER_2027, "LEC0101");
        add(p, "CSC207H1", FALL_2027);
        return p;
    }

    private static Plan completeSchedule() {
        Plan p = plan("Complete schedule");
        add(p, "CSC110Y1", FALL_2026, "LEC0101", "TUT0101");
        add(p, "MAT135H1", FALL_2026, "LEC0301", "TUT0301");
        add(p, "STA130H1", FALL_2026, "LEC0101", "TUT0101");
        add(p, "PSY100H1", FALL_2026, "LEC0101");
        add(p, "ANT100Y1", FULL_YEAR_2026, "LEC0101", "TUT0301");
        add(p, "CSC111H1", WINTER_2027, "LEC0101", "TUT0101");
        add(p, "MAT136H1", WINTER_2027, "LEC0201", "TUT0301");
        add(p, "ECO102H1", WINTER_2027, "LEC0101", "TUT0101");
        add(p, "SOC100H1", WINTER_2027, "LEC2501", "TUT0101");
        return p;
    }

    private static Plan clashesInBothTerms() {
        Plan p = plan("Clashes in both terms");
        add(p, "ANT100Y1", FULL_YEAR_2026, "LEC0101", "TUT0101");
        add(p, "CSC110Y1", FALL_2026, "LEC0201", "TUT0101");
        add(p, "MAT135H1", FALL_2026, "LEC0301", "TUT0101");
        add(p, "PSY100H1", FALL_2026, "LEC0101");
        add(p, "ECO101H1", FALL_2026, "LEC0501", "TUT0101");
        add(p, "CSC148H1", WINTER_2027, "LEC0201", "TUT0101");
        add(p, "MAT136H1", WINTER_2027, "LEC0201", "TUT0101");
        add(p, "ECO102H1", WINTER_2027, "LEC0101", "TUT0301");
        add(p, "SOC100H1", WINTER_2027, "LEC2501", "TUT0101");
        return p;
    }

    private static Plan winterOnly() {
        Plan p = plan("Winter only");
        add(p, "CSC148H1", WINTER_2027, "LEC0101", "TUT0401");
        add(p, "CHM135H1", WINTER_2027, "LEC0101", "TUT0101", "PRA0301");
        add(p, "MAT136H1", WINTER_2027, "LEC0601", "TUT0301");
        add(p, "ECO102H1", WINTER_2027, "LEC0201", "TUT0101");
        add(p, "STA130H1", WINTER_2027, "LEC0101", "TUT0101");
        add(p, "PSY100H1", WINTER_2027, "LEC0101");
        return p;
    }

    private static Plan eveningAndAsynchronous() {
        Plan p = plan("Evening and asynchronous");
        add(p, "ANT100Y1", FULL_YEAR_2026, "LEC0201", "TUT0101");
        add(p, "CSC108H1", FALL_2026, "LEC0101");
        add(p, "ECO101H1", FALL_2026, "LEC5101", "TUT5101");
        add(p, "PSY100H1", FALL_2026, "LEC0101");
        add(p, "MAT135H1", FALL_2026, "LEC5101", "TUT0101");
        add(p, "CSC148H1", WINTER_2027, "LEC5101", "TUT5101");
        add(p, "ECO102H1", WINTER_2027, "LEC5101", "TUT5101");
        add(p, "STA130H1", WINTER_2027, "LEC0101", "TUT0101");
        add(p, "MAT136H1", WINTER_2027, "LEC0101", "TUT0301");
        return p;
    }

    private static Plan sameCourseTwice() {
        Plan p = plan("Same course twice");
        add(p, "CSC148H1", FALL_2026, "LEC0101", "TUT0101");
        add(p, "MAT135H1", FALL_2026, "LEC0301", "TUT0301");
        add(p, "PSY100H1", FALL_2026, "LEC0101");
        add(p, "ECO101H1", FALL_2026, "LEC0401", "TUT0201");
        add(p, "STA130H1", FALL_2026, "LEC0201", "TUT0101");
        add(p, "CSC148H1", WINTER_2027, "LEC0101", "TUT0201");
        add(p, "MAT136H1", WINTER_2027, "LEC0301", "TUT0101");
        add(p, "ECO102H1", WINTER_2027, "LEC0201", "TUT0101");
        add(p, "SOC100H1", WINTER_2027, "LEC2501", "TUT0101");
        add(p, "CSC165H1", WINTER_2027, "LEC0101");
        return p;
    }

    private static Plan problems() {
        Plan p = plan("Problems");
        add(p, "CSC148H1", FALL_2026, "LEC0101", "TUT9999");
        add(p, "ABC123H1", FALL_2026);
        return p;
    }

    private static Plan nothingThisYear() {
        Plan p = plan("Nothing this year");
        add(p, "CSC108H1", FALL_2025);
        add(p, "CSC207H1", FALL_2027);
        return p;
    }
}

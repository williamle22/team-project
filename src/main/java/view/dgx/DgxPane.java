package view.dgx;

import java.awt.CardLayout;
import java.util.UUID;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import view.SearchPanel;
import view.graduation.GraduationPanel;
import javax.swing.JTabbedPane;
import view.GradesPanel;
import view.timetable.TimetableView;

// Split pane with course search and a planner/graduation card stack.
/** Represents data used by this part of the application. */
public class DgxPane extends JSplitPane {
    private final SearchPanel searchPanel;
    private final AcademicPlannerPanel academicPlannerPanel;
    private final GraduationPanel graduationPanel;
    private final UUID planId;
    private final JPanel plannerPages = new JPanel(new CardLayout());

    /** Creates a dgx pane. */
    public DgxPane(UUID planId, SearchPanel searchPanel, AcademicPlannerPanel academicPlannerPanel,
            GraduationPanel graduationPanel, GradesPanel gradesPanel, TimetableView timetableView) {
        super(JSplitPane.HORIZONTAL_SPLIT);

        this.searchPanel = searchPanel;
        this.planId = planId;
        this.academicPlannerPanel = academicPlannerPanel;
        this.graduationPanel = graduationPanel;
        graduationPanel.setPlanId(planId);

        plannerPages.add(academicPlannerPanel, "planner");
        plannerPages.add(graduationPanel, "graduation");
        academicPlannerPanel.setSeeDetailsAction(this::showGraduation);
        academicPlannerPanel.setRefreshGraduationAction(graduationPanel::refresh);
        graduationPanel.setBackAction(this::showPlanner);
        graduationPanel.check(planId);

        // setLeftComponent(searchPanel);
        // setRightComponent(plannerPages);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Planner", plannerPages);
        tabs.addTab("Grades", gradesPanel);
        tabs.addTab("Timetable", timetableView);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == timetableView) {
                timetableView.open(planId);
            }
        });

        setLeftComponent(searchPanel);
        setRightComponent(tabs);

        setResizeWeight(0.25);
        setDividerLocation(250);
        setDividerSize(8);
    }

    private void showGraduation() {
        graduationPanel.check(planId);
        ((CardLayout) plannerPages.getLayout()).show(plannerPages, "graduation");
    }

    private void showPlanner() {
        ((CardLayout) plannerPages.getLayout()).show(plannerPages, "planner");
    }
}

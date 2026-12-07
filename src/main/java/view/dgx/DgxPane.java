package view.dgx;

import java.util.UUID;
import view.ProportionalSplitPane;
import view.SearchPanel;
import javax.swing.JTabbedPane;
import view.GradesPanel;
import view.timetable.TimetableView;

/** Represents data used by this part of the application. */
public class DgxPane extends ProportionalSplitPane {
    private final SearchPanel searchPanel;
    private final AcademicPlannerPanel academicPlannerPanel;
    private final UUID planId;

    /** Creates a dgx pane. */
    public DgxPane(UUID planId, SearchPanel searchPanel, AcademicPlannerPanel academicPlannerPanel,
            GradesPanel gradesPanel, TimetableView timetableView) {
        super(0.22);

        this.searchPanel = searchPanel;
        this.planId = planId;
        this.academicPlannerPanel = academicPlannerPanel;
        academicPlannerPanel.refreshGraduationEvaluation();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Planner", academicPlannerPanel);
        tabs.addTab("Grades", gradesPanel);
        tabs.addTab("Timetable", timetableView);

        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == timetableView) {
                timetableView.open(planId);
            }
        });

        setLeftComponent(searchPanel);
        setRightComponent(tabs);

        setDividerSize(8);
    }
}

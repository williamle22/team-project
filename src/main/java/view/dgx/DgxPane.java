package view.dgx;

import javax.swing.JSplitPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.util.UUID;
import view.SearchPanel;
import view.graduation.GraduationPanel;

// Split pane with course search and a planner/graduation card stack.
public class DgxPane extends JSplitPane {
    private final SearchPanel searchPanel;
    private final AcademicPlannerPanel academicPlannerPanel;
    private final GraduationPanel graduationPanel;
    private final UUID planId;
    private final JPanel plannerPages = new JPanel(new CardLayout());

    public DgxPane(UUID planId, SearchPanel searchPanel, AcademicPlannerPanel academicPlannerPanel,
                   GraduationPanel graduationPanel) {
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

        setLeftComponent(searchPanel);
        setRightComponent(plannerPages);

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

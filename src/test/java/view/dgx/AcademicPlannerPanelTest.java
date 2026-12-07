package view.dgx;

import entity.degree.DegreeType;
import interface_adapter.check_eligibility.EligibilityViewModel;
import interface_adapter.check_graduation.CheckGraduationController;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerTerm;
import interface_adapter.search_programs.SearchProgramsViewModel;
import org.junit.jupiter.api.Test;
import view.eligibility.EligibilityView;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcademicPlannerPanelTest {
    private static final PlanController CONTROLLER = new PlanController(input -> {}, input -> {}, input -> {},
            input -> {}, input -> {}, input -> {}, input -> {});

    private final AcademicPlannerViewModel viewModel = new AcademicPlannerViewModel();

    private AcademicPlannerPanel panel(int terms) throws Exception {
        List<PlannerTerm> rows = new ArrayList<>();
        for (int i = 0; i < terms; i++) {
            rows.add(new PlannerTerm(2026 + i, "FALL", List.of()));
        }
        viewModel.setState(new AcademicPlannerState(rows, ""));
        AcademicPlannerPanel panel = new AcademicPlannerPanel(UUID.randomUUID(), DegreeType.HBSC, viewModel,
                CONTROLLER, new SearchProgramsViewModel(), null, new GraduationViewModel(),
                new CheckGraduationController(input -> {}), new EligibilityView(new EligibilityViewModel()),
                GraduationViews.FOCUS);
        panel.getSplit().setSize(700, 2000);
        panel.getSplit().doLayout();
        SwingUtilities.invokeAndWait(() -> {});
        return panel;
    }

    @Test
    void termsCannotShrinkBelowTwoAndAHalfRows() throws Exception {
        JSplitPane split = panel(10).getSplit();
        int min = split.getTopComponent().getMinimumSize().height;

        split.setDividerLocation(10);

        assertEquals(min, split.getDividerLocation());
    }

    @Test
    void termsStartAtHalfTheHeightButNotPastTheirLastRow() throws Exception {
        AcademicPlannerPanel panel = panel(10);
        JSplitPane split = panel.getSplit();
        TermSectionPanel terms = (TermSectionPanel) split.getTopComponent();

        assertEquals(terms.contentHeight(), split.getDividerLocation());

        split.setDividerLocation(1900);

        assertEquals(terms.contentHeight(), split.getDividerLocation());
        assertTrue(terms.contentHeight() > terms.getMinimumSize().height);
    }

    @Test
    void fewTermsStillGetTheMinimumHeight() throws Exception {
        JSplitPane split = panel(1).getSplit();

        split.setDividerLocation(1900);

        assertEquals(split.getTopComponent().getMinimumSize().height, split.getDividerLocation());
    }
}

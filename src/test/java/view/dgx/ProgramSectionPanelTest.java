package view.dgx;

import entity.plan.ProgramStatus;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlannerProgram;
import interface_adapter.search_programs.SearchProgramsViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.dgx.GraduationViews.find;

class ProgramSectionPanelTest {
    private static final List<PlannerProgram> PROGRAMS = List.of(
            new PlannerProgram("ASMAJ1689", "Computer Science Major", ProgramStatus.ENROLLED),
            new PlannerProgram("ASMIN1165", "Mathematics Minor", ProgramStatus.INTENDED));

    private final AcademicPlannerViewModel planner = new AcademicPlannerViewModel();
    private final ProgramSectionPanel section = new ProgramSectionPanel(UUID.randomUUID(), planner,
            new SearchProgramsViewModel(), null, null, new GraduationViewModel(), GraduationViews.FOCUS);

    private void redraw() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            planner.setState(new AcademicPlannerState(List.of(), PROGRAMS, ""));
            planner.firePropertyChanged();
        });
    }

    @Test
    void eachProgramHasCollapsedDetails() throws Exception {
        redraw();

        assertEquals(2, find(section.getCards(), DisclosureButton.class).size());
        assertEquals(2, find(section.getCards(), EvaluationDetails.class).size());
        assertFalse(find(section.getCards(), EvaluationDetails.class).get(0).isVisible());
    }

    @Test
    void openProgramsStayOpenAfterARedraw() throws Exception {
        redraw();
        find(section.getCards(), DisclosureButton.class).get(0).doClick();

        redraw();

        List<DisclosureButton> arrows = find(section.getCards(), DisclosureButton.class);
        List<EvaluationDetails> details = find(section.getCards(), EvaluationDetails.class);
        assertTrue(arrows.get(0).isExpanded());
        assertTrue(details.get(0).isVisible());
        assertFalse(arrows.get(1).isExpanded());
        assertFalse(details.get(1).isVisible());
    }
}

package view.dgx;

import entity.degree.DegreeType;
import interface_adapter.check_graduation.CheckGraduationController;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import org.junit.jupiter.api.Test;
import use_case.check_graduation.CheckGraduationInputData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.dgx.GraduationViews.publish;
import static view.dgx.GraduationViews.state;

class DegreeSectionPanelTest {
    private static final UUID PLAN = UUID.randomUUID();

    private final GraduationViewModel viewModel = new GraduationViewModel();
    private final List<CheckGraduationInputData> checks = new ArrayList<>();
    private final DegreeSectionPanel section =
            new DegreeSectionPanel(PLAN, DegreeType.HBSC, viewModel, new CheckGraduationController(checks::add),
                    GraduationViews.FOCUS);

    @Test
    void checksInTheChosenMode() {
        section.check();
        section.getWholePlan().doClick();

        assertEquals(List.of(new CheckGraduationInputData(PLAN, false), new CheckGraduationInputData(PLAN, true)),
                checks);
    }

    @Test
    void showsTheSummaryOrTheError() throws Exception {
        publish(viewModel, state(List.of(), List.of(), List.of(), List.of()));
        assertEquals("Not ready to graduate yet", section.getSummary().getText());

        GraduationState failed = new GraduationState();
        failed.setError("Course data is still loading.");
        publish(viewModel, failed);
        assertEquals("Course data is still loading.", section.getSummary().getText());
    }

    @Test
    void arrowOpensAndClosesTheDetails() {
        assertFalse(section.getDetails().isVisible());

        section.getArrow().doClick();

        assertTrue(section.getArrow().isExpanded());
        assertTrue(section.getDetails().isVisible());

        section.getArrow().doClick();

        assertFalse(section.getDetails().isVisible());
    }
}

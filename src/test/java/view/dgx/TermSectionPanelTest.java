package view.dgx;

import interface_adapter.check_eligibility.CourseEligibilityView;
import interface_adapter.check_eligibility.EligibilityState;
import interface_adapter.check_eligibility.EligibilityViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerCourse;
import interface_adapter.dgx.PlannerTerm;
import org.junit.jupiter.api.Test;
import view.CourseFocus;
import view.eligibility.EligibilityView;
import view.eligibility.StatusBadge;

import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermSectionPanelTest {
    private static final PlanController CONTROLLER = new PlanController(input -> { }, input -> { }, input -> { },
            input -> { }, input -> { }, input -> { }, input -> { });
    private static final UUID PLAN = UUID.randomUUID();
    private static final PlannerCourse CSC148 = new PlannerCourse(UUID.randomUUID(), "CSC148H1");
    private static final List<PlannerTerm> TERMS = List.of(new PlannerTerm(2026, "FALL", List.of(CSC148)));

    private final EligibilityViewModel viewModel = new EligibilityViewModel();
    private final CourseFocus focus = new CourseFocus(code -> { }, () -> { });

    private TermSectionPanel section() {
        TermSectionPanel section = new TermSectionPanel(PLAN, CONTROLLER, new EligibilityView(viewModel), focus);
        section.setTerms(TERMS);
        return section;
    }

    private void checked(UUID planId) {
        EligibilityState state = new EligibilityState();
        state.setPlanId(planId);
        state.setCourses(Map.of(CSC148.getPlannedCourseId(), new CourseEligibilityView(CSC148.getPlannedCourseId(),
                "CSC148H1", "not met", "Missing CSC108H1", List.of(), List.of())));
        state.setPlanWarnings(List.of("MAT1** is an unspecified transfer credit"));
        state.setTermWarnings(Map.of("Fall 2026", List.of("CSC148H1 appears 2 times (retake?)")));
        viewModel.setState(state);
    }

    private static CourseBox box(TermSectionPanel section) {
        return section.getRows().get(0).getCourseBoxes().get(0);
    }

    @Test
    void showsTheLatestResultsWhenTermsAreRedrawn() {
        checked(PLAN);

        TermSectionPanel section = section();

        assertEquals(StatusBadge.colourFor("not met"), TermRowPanelTest.outline(box(section)));
        assertEquals(StatusBadge.colourFor("review"), TermRowPanelTest.underline(section.getRows().get(0)));
        assertEquals(StatusBadge.colourFor("review"), TermRowPanelTest.underline(section.getColumnHeader()));
    }

    @Test
    void redrawingKeepsTheActiveCourse() {
        TermSectionPanel section = section();
        CourseBox before = box(section);
        for (MouseListener l : before.getMouseListeners()) {
            l.mousePressed(new MouseEvent(before, MouseEvent.MOUSE_PRESSED, 0, 0, 2, 2, 1, false, MouseEvent.BUTTON1));
        }

        section.setTerms(TERMS);

        CourseBox after = box(section);
        assertTrue(after != before && after.isActive());
        focus.deactivate();
        assertFalse(after.isActive());
    }

    @Test
    void ignoresResultsForAnotherPlan() {
        checked(UUID.randomUUID());

        TermSectionPanel section = section();

        assertEquals(new Color(0xD9D9D9), TermRowPanelTest.outline(box(section)));
        assertNull(box(section).getToolTipText());
        assertEquals(new Color(0xE5E5E5), TermRowPanelTest.underline(section.getRows().get(0)));
        assertEquals(new Color(0xE5E5E5), TermRowPanelTest.underline(section.getColumnHeader()));
    }

    @Test
    void showsNewResultsWithoutRedrawingTerms() throws Exception {
        TermSectionPanel section = section();
        CourseBox before = box(section);

        checked(PLAN);
        viewModel.firePropertyChanged();
        SwingUtilities.invokeAndWait(() -> { });
        section.showEligibility();

        assertSame(before, box(section));
        assertEquals(StatusBadge.colourFor("not met"), TermRowPanelTest.outline(before));
    }
}

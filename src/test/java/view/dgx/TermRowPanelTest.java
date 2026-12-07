package view.dgx;

import interface_adapter.check_eligibility.CourseEligibilityView;
import interface_adapter.check_eligibility.EligibilityState;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerCourse;
import interface_adapter.dgx.PlannerTerm;
import org.junit.jupiter.api.Test;
import view.eligibility.StatusBadge;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.JLabel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermRowPanelTest {
    private static final PlanController CONTROLLER = new PlanController(input -> { }, input -> { }, input -> { },
            input -> { }, input -> { }, input -> { }, input -> { });

    private static TermRowPanel row(int courses) {
        List<PlannerCourse> codes = new ArrayList<>();
        for (int i = 0; i < courses; i++) {
            codes.add(new PlannerCourse(UUID.randomUUID(), "CSC" + (100 + i) + "H1"));
        }
        return new TermRowPanel(UUID.randomUUID(), new PlannerTerm(2026, "FALL", codes), CONTROLLER, active -> { });
    }

    private static void layOut(TermRowPanel row, int width) {
        row.addNotify();
        row.setSize(width, row.getPreferredSize().height);
        row.validate();
        row.setSize(width, row.getPreferredSize().height);
        row.invalidate();
        row.validate();
    }

    private static void collectBoxes(Component c, List<CourseBox> boxes) {
        if (c instanceof CourseBox) {
            boxes.add((CourseBox) c);
        }
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                collectBoxes(child, boxes);
            }
        }
    }

    @Test
    void asksForNoWidthSoTheListDecides() {
        assertEquals(0, row(3).getPreferredSize().width);
    }

    @Test
    void keepsTheStandardHeightForAFewCourses() {
        TermRowPanel row = row(2);

        layOut(row, 700);

        assertEquals(54, row.getPreferredSize().height);
    }

    @Test
    void growsSoEveryCourseShowsWhenTheyWrap() {
        TermRowPanel row = row(9);

        layOut(row, 500);

        assertTrue(row.getPreferredSize().height > 54);
        List<CourseBox> boxes = new ArrayList<>();
        collectBoxes(row, boxes);
        assertEquals(9, boxes.size());
        for (CourseBox box : boxes) {
            assertTrue(box.getY() + box.getHeight() <= box.getParent().getHeight(), box.getY() + " is cut off");
        }
    }

    @Test
    void neverStretchesTaller() {
        TermRowPanel row = row(2);

        assertEquals(row.getPreferredSize().height, row.getMaximumSize().height);
        assertEquals(Integer.MAX_VALUE, row.getMaximumSize().width);
    }

    @Test
    void outlinesEachCourseByItsResult() {
        TermRowPanel row = row(4);
        List<CourseBox> boxes = row.getCourseBoxes();
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(
                boxes.get(0).getPlannedCourseId(), result(boxes.get(0), "not met", List.of()),
                boxes.get(1).getPlannedCourseId(), result(boxes.get(1), "review", List.of()),
                boxes.get(2).getPlannedCourseId(), result(boxes.get(2), "met", List.of("Not offered in Summer")),
                boxes.get(3).getPlannedCourseId(), result(boxes.get(3), "met", List.of())));

        row.showEligibility(state);

        assertEquals(StatusBadge.colourFor("not met"), outline(boxes.get(0)));
        assertEquals(StatusBadge.colourFor("review"), outline(boxes.get(1)));
        assertEquals(StatusBadge.colourFor("review"), outline(boxes.get(2)));
        assertEquals(new Color(0xD9D9D9), outline(boxes.get(3)));
        assertEquals("<html><b>Summary for CSC102H1</b><br>• Not offered in Summer</html>",
                boxes.get(2).getToolTipText());
        assertEquals(boxes.get(2).getToolTipText(), ((JLabel) boxes.get(2).getComponent(0)).getToolTipText());
    }

    @Test
    void tooltipSkipsAWarningThatRepeatsTheSummary() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), new CourseEligibilityView(box.getPlannedCourseId(),
                "CSC100H1", "not met", "Not offered in Winter 2027", List.of(),
                List.of("Not offered in Winter 2027", "Other warning"))));

        row.showEligibility(state);

        assertEquals("<html><b>Not offered in Winter 2027</b><br>• Other warning</html>", box.getToolTipText());
    }

    @Test
    void clearsCoursesWithoutAResult() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), result(box, "not met", List.of())));
        row.showEligibility(state);

        row.showEligibility(new EligibilityState());

        assertEquals(new Color(0xD9D9D9), outline(box));
        assertNull(box.getToolTipText());
    }

    @Test
    void highlightingKeepsTheCourseSize() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        Dimension before = box.getPreferredSize();
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), result(box, "not met", List.of())));

        row.showEligibility(state);

        assertEquals(before, box.getPreferredSize());
    }

    @Test
    void underlinesTheTermWithItsWarnings() {
        TermRowPanel row = row(1);
        EligibilityState state = new EligibilityState();
        state.setTermWarnings(Map.of("Fall 2026", List.of("CSC100H1 appears 2 times (retake?)"),
                "Winter 2027", List.of("other term")));
        int height = row.getPreferredSize().height;

        row.showEligibility(state);

        assertEquals(StatusBadge.colourFor("review"), underline(row));
        assertEquals(height, row.getPreferredSize().height);
        row.setSize(700, height);
        assertEquals("<html>• CSC100H1 appears 2 times (retake?)</html>", row.getToolTipText(at(row, height - 1)));
        assertNull(row.getToolTipText(at(row, 0)));
    }

    @Test
    void termWithoutWarningsKeepsTheGreyLine() {
        TermRowPanel row = row(1);
        EligibilityState state = new EligibilityState();
        state.setTermWarnings(Map.of("Winter 2027", List.of("other term")));
        row.setSize(700, row.getPreferredSize().height);

        row.showEligibility(state);

        assertEquals(new Color(0xE5E5E5), underline(row));
        assertNull(row.getToolTipText(at(row, row.getHeight() - 1)));
    }

    private static CourseEligibilityView result(CourseBox box, String status, List<String> warnings) {
        String code = ((JLabel) box.getComponent(0)).getText();
        return new CourseEligibilityView(box.getPlannedCourseId(), code, status, "Summary for " + code, List.of(),
                warnings);
    }

    static Color outline(CourseBox box) {
        return ((LineBorder) ((CompoundBorder) box.getBorder()).getOutsideBorder()).getLineColor();
    }

    static Color underline(UnderlinedPanel panel) {
        return ((MatteBorder) ((CompoundBorder) panel.getBorder()).getOutsideBorder()).getMatteColor();
    }

    static MouseEvent at(Component c, int y) {
        return new MouseEvent(c, MouseEvent.MOUSE_MOVED, 0, 0, 10, y, 0, false);
    }
}

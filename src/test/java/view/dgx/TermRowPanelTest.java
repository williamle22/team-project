package view.dgx;

import interface_adapter.check_eligibility.CourseEligibilityView;
import interface_adapter.check_eligibility.EligibilityState;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerCourse;
import interface_adapter.dgx.PlannerTerm;
import use_case.add_course_to_plan.AddCourseToPlanInputData;
import org.junit.jupiter.api.Test;
import view.CourseFocus;
import view.eligibility.StatusBadge;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.swing.JLabel;
import javax.swing.TransferHandler;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermRowPanelTest {
    private static final PlanController CONTROLLER = new PlanController(input -> { }, input -> { }, input -> { },
            input -> { }, input -> { }, input -> { }, input -> { });

    private final List<String> shown = new ArrayList<>();
    private final CourseFocus focus = new CourseFocus(shown::add, () -> shown.add("(cleared)"));

    private TermRowPanel row(int courses) {
        List<PlannerCourse> codes = new ArrayList<>();
        for (int i = 0; i < courses; i++) {
            codes.add(new PlannerCourse(UUID.randomUUID(), "CSC" + (100 + i) + "H1"));
        }
        return new TermRowPanel(UUID.randomUUID(), new PlannerTerm(2026, "FALL", codes), CONTROLLER, active -> { },
                focus);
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
    void metCourseHasNoTooltip() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), result(box, "met", List.of())));

        row.showEligibility(state);

        assertNull(box.getToolTipText());
        assertNull(((JLabel) box.getComponent(0)).getToolTipText());
    }

    @Test
    void leavingACourseClearsTheDetails() {
        CourseBox box = row(1).getCourseBoxes().get(0);

        for (MouseListener l : box.getMouseListeners()) {
            l.mouseEntered(event(box, MouseEvent.MOUSE_ENTERED));
            l.mouseExited(new MouseEvent(box, MouseEvent.MOUSE_EXITED, 0, 0, -5, -5, 0, false));
        }

        assertEquals(List.of("CSC100H1", "(cleared)"), shown);
    }

    @Test
    void movingOntoTheCodeLabelKeepsTheDetails() {
        CourseBox box = row(1).getCourseBoxes().get(0);
        box.setSize(80, 24);

        for (MouseListener l : box.getMouseListeners()) {
            l.mouseExited(new MouseEvent(box, MouseEvent.MOUSE_EXITED, 0, 0, 10, 10, 0, false));
        }

        assertEquals(List.of(), shown);
    }

    @Test
    void droppingACourseBackOnItsOwnTermDoesNothing() {
        List<AddCourseToPlanInputData> moves = new ArrayList<>();
        PlanController controller = new PlanController(moves::add, input -> { }, input -> { }, input -> { },
                input -> { }, input -> { }, input -> { });
        TermRowPanel row = new TermRowPanel(UUID.randomUUID(), new PlannerTerm(2026, "FALL", List.of()), controller,
                active -> { }, focus);
        TransferHandler handler = row.getTransferHandler();

        assertFalse(handler.importData(new TransferHandler.TransferSupport(row,
                new StringSelection("MOVE|2026|FALL|CSC148H1"))));
        assertTrue(handler.importData(new TransferHandler.TransferSupport(row,
                new StringSelection("MOVE|2027|WINTER|CSC148H1"))));
        assertEquals(1, moves.size());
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

    @Test
    void tooltipShowsTheCountAndCalendarText() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), new CourseEligibilityView(box.getPlannedCourseId(),
                "CSC100H1", "not met", "Missing CSC110Y1", List.of(),
                List.of("Not offered in Summer 2027", "Taken for CR/NCR"), "2 of 4 requirements not met",
                List.of("Prerequisite: CSC110Y1 (70% or higher)", "Not offered in Summer 2027"))));

        row.showEligibility(state);

        assertEquals("<html><b>2 of 4 requirements not met</b><br>Prerequisite: CSC110Y1 (70% or higher)"
                + "<br>Not offered in Summer 2027<br>• Taken for CR/NCR</html>", box.getToolTipText());
    }

    @Test
    void hoveringACourseShowsItsDetails() {
        CourseBox box = row(1).getCourseBoxes().get(0);

        for (MouseListener l : box.getMouseListeners()) {
            l.mouseEntered(event(box, MouseEvent.MOUSE_ENTERED));
        }

        assertEquals(List.of("CSC100H1"), shown);
    }

    @Test
    void pressingACourseMakesItActiveUntilAnotherIsPressed() {
        List<CourseBox> boxes = row(2).getCourseBoxes();
        Dimension size = boxes.get(0).getPreferredSize();

        press(boxes.get(0));

        assertTrue(boxes.get(0).isActive());
        assertEquals(new Color(0x2675BF), outline(boxes.get(0)));
        assertEquals(3, ((LineBorder) ((CompoundBorder) boxes.get(0).getBorder()).getOutsideBorder()).getThickness());
        assertEquals(size, boxes.get(0).getPreferredSize());
        assertEquals(List.of("CSC100H1"), shown);

        press(boxes.get(1));

        assertTrue(boxes.get(1).isActive());
        assertEquals(new Color(0xD9D9D9), outline(boxes.get(0)));
        assertEquals(List.of("CSC100H1", "(cleared)", "CSC101H1"), shown);
    }

    @Test
    void anActiveCourseKeepsItsStatusColour() {
        TermRowPanel row = row(1);
        CourseBox box = row.getCourseBoxes().get(0);
        EligibilityState state = new EligibilityState();
        state.setCourses(Map.of(box.getPlannedCourseId(), result(box, "not met", List.of())));
        row.showEligibility(state);

        press(box);

        assertEquals(StatusBadge.colourFor("not met"), outline(box));
        focus.deactivate();
        assertEquals(2, ((LineBorder) ((CompoundBorder) box.getBorder()).getOutsideBorder()).getThickness());
    }

    @Test
    void hoveringIsIgnoredWhileACourseIsActive() {
        List<CourseBox> boxes = row(2).getCourseBoxes();
        press(boxes.get(0));

        for (MouseListener l : boxes.get(1).getMouseListeners()) {
            l.mouseEntered(event(boxes.get(1), MouseEvent.MOUSE_ENTERED));
        }

        assertEquals(List.of("CSC100H1"), shown);
    }

    private static void press(CourseBox box) {
        for (MouseListener l : box.getMouseListeners()) {
            l.mousePressed(event(box, MouseEvent.MOUSE_PRESSED));
        }
    }

    private static MouseEvent event(Component c, int id) {
        return new MouseEvent(c, id, 0, 0, 2, 2, 1, false, MouseEvent.BUTTON1);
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

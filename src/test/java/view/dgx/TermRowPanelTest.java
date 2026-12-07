package view.dgx;

import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerTerm;
import org.junit.jupiter.api.Test;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TermRowPanelTest {
    private static final PlanController CONTROLLER = new PlanController(input -> { }, input -> { }, input -> { },
            input -> { }, input -> { }, input -> { }, input -> { });

    private static TermRowPanel row(int courses) {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < courses; i++) {
            codes.add("CSC" + (100 + i) + "H1");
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
}

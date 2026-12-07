package view;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CourseFocusTest {
    private static final String CLEARED = "(cleared)";

    private final List<String> shown = new ArrayList<>();
    private final List<String> deactivated = new ArrayList<>();
    private final CourseFocus focus = new CourseFocus(shown::add, () -> shown.add(CLEARED));

    @Test
    void pickingPassesTheCodeToThePicker() {
        List<String> picked = new ArrayList<>();
        Runnable onUnpick = () -> {};
        focus.pick("CSC108H1", onUnpick);
        focus.setPicker((code, callback) -> picked.add(code + (callback == onUnpick ? " with callback" : "")));

        focus.pick("CSC148H1", onUnpick);

        assertEquals(List.of("CSC148H1 with callback"), picked);
    }

    @Test
    void hoverShowsDetailsUntilTheMouseLeaves() {
        focus.hover("CSC148H1");
        focus.unhover();

        assertEquals(List.of("CSC148H1", CLEARED), shown);
    }

    @Test
    void hoverIsIgnoredWhileACourseIsActive() {
        focus.activate(new JPanel(), "a", "CSC148H1", () -> { });

        focus.hover("CSC207H1");
        focus.unhover();

        assertEquals(List.of("CSC148H1"), shown);
    }

    @Test
    void activatingAnotherCourseDeactivatesTheFirst() {
        focus.activate(new JPanel(), "a", "CSC148H1", () -> deactivated.add("CSC148H1"));

        focus.activate(new JPanel(), "b", "CSC207H1", () -> deactivated.add("CSC207H1"));

        assertEquals(List.of("CSC148H1", CLEARED, "CSC207H1"), shown);
        assertEquals(List.of("CSC148H1"), deactivated);
        assertTrue(focus.isActive("b"));
        assertFalse(focus.isActive("a"));
    }

    @Test
    void activatingWithinTheSameOwnerKeepsItActive() {
        JPanel grid = new JPanel();
        focus.activate(grid, "a", "CSC148H1", () -> deactivated.add("first"));

        focus.activate(grid, "b", "CSC207H1", () -> deactivated.add("second"));

        assertEquals(List.of(), deactivated);
        assertTrue(focus.isActive("b"));
        focus.deactivate();
        assertEquals(List.of("second"), deactivated);
    }

    @Test
    void pressingOutsideTheActiveCourseDeactivatesItAndClearsTheDetails() {
        focus.activate(new JPanel(), "a", "CSC148H1", () -> deactivated.add("CSC148H1"));

        focus.pressed(new JPanel());
        focus.pressed(new JPanel());

        assertEquals(List.of("CSC148H1"), deactivated);
        assertEquals(List.of("CSC148H1", CLEARED), shown);
        assertFalse(focus.isActive("a"));
    }

    @Test
    void pressingInsideTheActiveCourseKeepsIt() {
        JPanel box = new JPanel();
        JLabel label = new JLabel("CSC148H1");
        box.add(label);
        focus.activate(box, "a", "CSC148H1", () -> deactivated.add("CSC148H1"));

        focus.pressed(label);
        focus.pressed(box);

        assertEquals(List.of(), deactivated);
        focus.pressed(null);
        assertEquals(List.of("CSC148H1"), deactivated);
    }

    @Test
    void pressingAnIgnoredAreaKeepsTheActiveCourse() {
        JPanel details = new JPanel();
        JLabel text = new JLabel("details");
        details.add(text);
        focus.ignore(details);
        focus.activate(new JPanel(), "a", "CSC148H1", () -> deactivated.add("CSC148H1"));

        focus.pressed(text);

        assertEquals(List.of(), deactivated);
        assertTrue(focus.isActive("a"));
    }

    @Test
    void reattachMovesTheActiveCourseToANewComponent() {
        JPanel oldBox = new JPanel();
        JPanel newBox = new JPanel();
        focus.activate(oldBox, "a", "CSC148H1", () -> deactivated.add("old"));

        focus.reattach(newBox, () -> deactivated.add("new"));
        focus.pressed(newBox);

        assertEquals(List.of(), deactivated);
        assertEquals(List.of("CSC148H1"), shown);
        focus.pressed(oldBox);
        assertEquals(List.of("new"), deactivated);
    }

    @Test
    void deactivatingWithNothingActiveDoesNothing() {
        focus.deactivate();

        assertEquals(List.of(), shown);
        assertFalse(focus.isActive(null));
    }
}

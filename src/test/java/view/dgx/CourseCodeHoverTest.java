package view.dgx;

import org.junit.jupiter.api.Test;
import view.CourseFocus;

import java.awt.Color;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CourseCodeHoverTest {
    private final List<String> shown = new ArrayList<>();
    private final List<String> picked = new ArrayList<>();
    private final List<Runnable> unpicks = new ArrayList<>();
    private final CourseFocus focus = new CourseFocus(shown::add, () -> shown.add("(cleared)"));
    private final WrappedText text = new WrappedText().add("Met by: CSC108H1 (Fall 2025), MAT137Y1", false, Color.GRAY);

    CourseCodeHoverTest() {
        CourseCodeHover.install(text, focus);
        focus.setPicker((code, onUnpick) -> {
            picked.add(code);
            unpicks.add(onUnpick);
        });
        text.setSize(500, 40);
    }

    private Point over(String part) throws Exception {
        Rectangle2D r = text.modelToView2D(text.getText().indexOf(part) + 1);
        return new Point((int) r.getCenterX(), (int) r.getCenterY());
    }

    private void move(Point point) {
        for (MouseMotionListener l : text.getMouseMotionListeners()) {
            l.mouseMoved(new MouseEvent(text, MouseEvent.MOUSE_MOVED, 0, 0, point.x, point.y, 0, false));
        }
    }

    private void press(Point point) {
        for (MouseListener l : text.getMouseListeners()) {
            l.mousePressed(new MouseEvent(text, MouseEvent.MOUSE_PRESSED, 0, 0, point.x, point.y, 1, false,
                    MouseEvent.BUTTON1));
        }
    }

    private void exit() {
        for (MouseListener l : text.getMouseListeners()) {
            l.mouseExited(new MouseEvent(text, MouseEvent.MOUSE_EXITED, 0, 0, 0, 0, 0, false));
        }
    }

    @Test
    void hoveringACodeUnderlinesItAndShowsItsDetails() throws Exception {
        move(over("CSC108H1"));
        move(over("SC108H1"));

        assertEquals(List.of("CSC108H1"), shown);
        assertEquals(1, text.getHighlighter().getHighlights().length);

        move(over("MAT137Y1"));
        exit();

        assertEquals(List.of("CSC108H1", "(cleared)", "MAT137Y1", "(cleared)"), shown);
        assertEquals(0, text.getHighlighter().getHighlights().length);
    }

    @Test
    void otherTextAndEmptySpaceShowNothing() throws Exception {
        move(over("Met by"));
        move(over("Fall"));
        move(new Point(490, 30));
        exit();

        assertEquals(List.of(), shown);
    }

    @Test
    void clickingACodePicksItAndKeepsItUnderlined() throws Exception {
        press(over("Fall"));
        press(over("CSC108H1"));
        exit();

        assertEquals(List.of("CSC108H1"), picked);
        assertEquals(1, text.getHighlighter().getHighlights().length);

        unpicks.get(0).run();

        assertEquals(0, text.getHighlighter().getHighlights().length);
    }
}

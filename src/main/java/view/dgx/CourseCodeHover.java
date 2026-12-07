package view.dgx;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.text.BadLocationException;
import javax.swing.text.Highlighter;
import javax.swing.text.JTextComponent;
import view.CourseFocus;

/**
 * Underlines a course code in a text component while the pointer is over it, and shows that course's details. Pressing
 * a code picks it, and the code stays underlined until it's unpicked.
 */
final class CourseCodeHover extends MouseAdapter {
    private static final Pattern CODE = Pattern.compile("[A-Z]{3}[A-D0-9]\\d{2}[HY]\\d");
    private static final Highlighter.HighlightPainter UNDERLINE = (g, start, end, bounds, text) -> {
        Rectangle2D first = view(text, start);
        int y = (int) first.getMaxY() - 1;
        g.setColor(text.getForeground());
        g.drawLine((int) first.getX(), y, (int) view(text, end).getX(), y);
    };

    private final JTextComponent text;
    private final CourseFocus focus;
    private Object highlight;
    private int start = -1;

    private CourseCodeHover(JTextComponent text, CourseFocus focus) {
        this.text = text;
        this.focus = focus;
    }

    static void install(JTextComponent text, CourseFocus focus) {
        CourseCodeHover hover = new CourseCodeHover(text, focus);
        text.addMouseListener(hover);
        text.addMouseMotionListener(hover);
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        show(codeAt(event.getPoint()));
    }

    @Override
    public void mousePressed(MouseEvent event) {
        Matcher code = codeAt(event.getPoint());
        if (code == null) {
            return;
        }
        try {
            Object pinned = text.getHighlighter().addHighlight(code.start(), code.end(), UNDERLINE);
            focus.pick(code.group(), () -> text.getHighlighter().removeHighlight(pinned));
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public void mouseExited(MouseEvent event) {
        show(null);
    }

    private Matcher codeAt(Point point) {
        int offset = text.viewToModel2D(point);
        Matcher code = CODE.matcher(content());
        while (code.find()) {
            Rectangle2D area = view(text, code.start()).createUnion(view(text, code.end()));
            if (code.start() <= offset && offset <= code.end() && area.contains(point)) {
                return code;
            }
        }
        return null;
    }

    private void show(Matcher code) {
        int next = code == null ? -1 : code.start();
        if (next == start) {
            return;
        }
        if (highlight != null) {
            text.getHighlighter().removeHighlight(highlight);
            highlight = null;
            focus.unhover();
        }
        start = next;
        if (code != null) {
            try {
                highlight = text.getHighlighter().addHighlight(code.start(), code.end(), UNDERLINE);
            } catch (BadLocationException e) {
                throw new IllegalStateException(e);
            }
            focus.hover(code.group());
        }
    }

    private String content() {
        try {
            return text.getDocument().getText(0, text.getDocument().getLength());
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Rectangle2D view(JTextComponent text, int offset) {
        try {
            return text.modelToView2D(offset);
        } catch (BadLocationException e) {
            throw new IllegalStateException(e);
        }
    }
}

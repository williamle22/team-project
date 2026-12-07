package view.dgx;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;
import view.CourseFocus;

/**
 * Markdown text that shows at most 3 lines, with a Show more link to expand it. Pointing to a course code in it shows
 * that course's details.
 */
final class ExpandableNote extends JPanel {
    private static final int LINES = 3;
    private static final Color LINK = new Color(0x1A5FB4);
    private static final String STYLE = "<style>p { margin-top: 0; margin-bottom: 2px }"
            + " ul, ol { margin-top: 0; margin-bottom: 2px; margin-left: 18px }</style>";

    private final JButton toggle = new JButton("Show more");
    private final NoteText text = new NoteText();
    private boolean expanded;

    ExpandableNote(String markdown, Color colour, boolean italic, CourseFocus focus) {
        super(new BorderLayout());
        setOpaque(false);
        Font font = UIManager.getFont("Label.font");
        text.setFont(italic ? font.deriveFont(Font.ITALIC) : font);
        text.setForeground(colour);
        text.setText("<html><head>" + STYLE + "</head><body>" + Markdown.toHtml(markdown) + "</body></html>");
        CourseCodeHover.install(text, focus);

        toggle.setBorder(BorderFactory.createEmptyBorder());
        toggle.setBorderPainted(false);
        toggle.setContentAreaFilled(false);
        toggle.setFocusable(false);
        toggle.setForeground(LINK);
        toggle.setFont(font.deriveFont(font.getSize2D() - 1f));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setVisible(false);
        toggle.addActionListener(e -> {
            expanded = !expanded;
            toggle.setText(expanded ? "Show less" : "Show more");
            text.revalidate();
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        south.setOpaque(false);
        south.add(toggle);
        add(text, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    JButton getToggle() {
        return toggle;
    }

    JEditorPane getText() {
        return text;
    }

    private final class NoteText extends JEditorPane {
        NoteText() {
            super("text/html", "");
            putClientProperty(HONOR_DISPLAY_PROPERTIES, true);
            setEditable(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(null);
            setMinimumSize(new Dimension(0, 0));
            ((DefaultCaret) getCaret()).setUpdatePolicy(DefaultCaret.NEVER_UPDATE);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            if (!expanded && lines() > LINES) {
                Insets insets = getInsets();
                size.height = LINES * lineHeight() + insets.top + insets.bottom;
            }
            return size;
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            boolean resized = width != getWidth();
            super.setBounds(x, y, width, height);
            toggle.setVisible(lines() > LINES);
            if (resized) {
                revalidate();
            }
        }

        private int lines() {
            Insets insets = getInsets();
            return (super.getPreferredSize().height - insets.top - insets.bottom) / lineHeight();
        }

        private int lineHeight() {
            return getFontMetrics(getFont()).getHeight();
        }
    }
}

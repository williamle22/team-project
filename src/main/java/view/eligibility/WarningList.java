package view.eligibility;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/** Shows warnings, one per line, each with a bullet. It hides itself when there are no warnings. */
public final class WarningList extends JTextArea {
    private static final Color WARNING_COLOUR = new Color(0xB26A00);
    private static final int WRAP_AT = 60;
    private static final int WRAP_WIDTH = 360;

    /** Creates an empty, hidden list. */
    public WarningList() {
        setForeground(WARNING_COLOUR);
        setFont(UIManager.getFont("Label.font"));
        setLineWrap(true);
        setWrapStyleWord(true);
        setEditable(false);
        setFocusable(false);
        setOpaque(false);
        setVisible(false);
        setMinimumSize(new Dimension(0, 0));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidate();
            }
        });
    }

    /** Shows {@code warnings}, one per line. Hides the list when {@code warnings} is empty. */
    public void setWarnings(List<String> warnings) {
        setText(text(warnings));
        setVisible(!warnings.isEmpty());
    }

    static String text(List<String> warnings) {
        StringBuilder sb = new StringBuilder();
        for (String w : warnings) {
            sb.append(sb.length() == 0 ? "" : "\n").append("• ").append(w);
        }
        return sb.toString();
    }

    /** Returns tooltip HTML with {@code heading} in bold, then each warning with a bullet. */
    public static String tooltip(String heading, List<String> warnings) {
        return tooltip(heading, List.of(), warnings);
    }

    /**
     * Returns tooltip HTML with {@code heading} in bold, then each line of {@code details}, then each warning with a
     * bullet. It leaves out an empty {@code heading}. If any line is longer than 60 characters, the text wraps at 360
     * pixels.
     */
    public static String tooltip(String heading, List<String> details, List<String> warnings) {
        List<String> lines = new ArrayList<>();
        if (!heading.isEmpty()) {
            lines.add("<b>" + escape(heading) + "</b>");
        }
        for (String d : details) {
            lines.add(escape(d));
        }
        for (String w : warnings) {
            lines.add("• " + escape(w));
        }
        boolean wrap = Stream.of(List.of(heading), details, warnings)
                             .flatMap(List::stream)
                             .anyMatch(line -> line.length() > WRAP_AT);
        String body = wrap ? "<body style='width: " + WRAP_WIDTH + "px'>" : "";
        return "<html>" + body + String.join("<br>", lines) + "</html>";
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

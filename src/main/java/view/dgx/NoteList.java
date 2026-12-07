package view.dgx;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import view.CourseFocus;

/** A bulleted list of notes, each of which collapses past 3 lines. It hides itself when there are no notes. */
final class NoteList extends JPanel {
    private final Color colour;
    private final boolean italic;
    private final CourseFocus focus;

    NoteList(Color colour, boolean italic, CourseFocus focus) {
        this.colour = colour;
        this.italic = italic;
        this.focus = focus;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    void setNotes(List<String> notes) {
        removeAll();
        for (String note : notes) {
            JLabel bullet = new JLabel("•");
            bullet.setForeground(colour);
            bullet.setVerticalAlignment(SwingConstants.TOP);
            JPanel row = new JPanel(new BorderLayout(6, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(bullet, BorderLayout.WEST);
            row.add(new ExpandableNote(note, colour, italic, focus), BorderLayout.CENTER);
            add(row);
        }
        setVisible(!notes.isEmpty());
        Layouts.measureAt(this, getWidth());
        revalidate();
        repaint();
    }
}

package view.dgx;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

/** Displays stub programs by name. */
final class ProgramSectionPanel extends JPanel {
    private static final List<String> PROGRAM_NAMES = List.of(
            "Computer Science Major",
            "Computer Science Minor"
    );

    ProgramSectionPanel() {
        super(new BorderLayout(0, 4));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JLabel title = new JLabel("Programs");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel();
        cards.setOpaque(false);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        for (String programName : PROGRAM_NAMES) {
            JPanel card = new JPanel(new BorderLayout());
            card.setOpaque(false);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)),
                    new EmptyBorder(4, 0, 4, 0)));
            JLabel name = new JLabel(programName);
            name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
            card.add(name, BorderLayout.CENTER);
            card.setAlignmentX(LEFT_ALIGNMENT);
            Dimension preferred = card.getPreferredSize();
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
            cards.add(card);
        }
        add(cards, BorderLayout.CENTER);
        Dimension preferred = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }
}

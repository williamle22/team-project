package view.dgx;

import entity.degree.DegreeType;
import interface_adapter.check_graduation.GraduationViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Displays the degree currently attached to a plan. */
final class DegreeSectionPanel extends JPanel {
    DegreeSectionPanel(DegreeType degree, Runnable seeDetails, GraduationViewModel graduationViewModel) {
        super(new BorderLayout(0, 4));
        Objects.requireNonNull(degree, "degree");
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JLabel title = new JLabel("Degree");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(title, BorderLayout.WEST);
        JButton details = new JButton("See details");
        details.addActionListener(e -> seeDetails.run());
        heading.add(details, BorderLayout.EAST);
        add(heading, BorderLayout.NORTH);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)), new EmptyBorder(8, 0, 8, 0)));
        JLabel name = new JLabel(degree.getTitle());
        name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
        JPanel degreeRow = new JPanel();
        degreeRow.setLayout(new BoxLayout(degreeRow, BoxLayout.X_AXIS));
        degreeRow.setOpaque(false);
        degreeRow.add(name);
        degreeRow.add(Box.createHorizontalStrut(14));
        GraduationProgressBar progress = GraduationProgressBar.forDegree(graduationViewModel);
        degreeRow.add(progress);
        card.add(degreeRow, BorderLayout.WEST);
        add(card, BorderLayout.CENTER);

        Dimension preferred = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }
}

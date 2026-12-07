package view.dgx;

import entity.degree.DegreeType;
import interface_adapter.check_graduation.CheckGraduationController;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import view.CourseFocus;
import view.WrapPanel;
import view.eligibility.StatusBadge;

/** Displays the degree currently attached to a plan. */
final class DegreeSectionPanel extends JPanel implements PropertyChangeListener {
    private final UUID planId;
    private final CheckGraduationController controller;
    private final StatusBadge badge = new StatusBadge();
    private final JLabel summary = new JLabel();
    private final JRadioButton completedOnly = new JRadioButton("Completed only", true);
    private final JRadioButton wholePlan = new JRadioButton("Whole plan");
    private final EvaluationDetails details;
    private final DisclosureButton arrow;

    DegreeSectionPanel(UUID planId, DegreeType degree, GraduationViewModel graduationViewModel,
            CheckGraduationController controller, CourseFocus focus) {
        super(new BorderLayout(0, 4));
        Objects.requireNonNull(degree, "degree");
        this.planId = planId;
        this.controller = controller;
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JLabel title = new JLabel("Degree");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        summary.setFont(summary.getFont().deriveFont(Font.BOLD));
        ButtonGroup mode = new ButtonGroup();
        mode.add(completedOnly);
        mode.add(wholePlan);
        completedOnly.setOpaque(false);
        wholePlan.setOpaque(false);
        completedOnly.addActionListener(e -> check());
        wholePlan.addActionListener(e -> check());
        JPanel heading = new WrapPanel(0, 4);
        heading.setOpaque(false);
        heading.add(title);
        heading.add(Box.createHorizontalStrut(12));
        heading.add(badge);
        heading.add(Box.createHorizontalStrut(6));
        heading.add(summary);
        heading.add(Box.createHorizontalStrut(12));
        heading.add(completedOnly);
        heading.add(wholePlan);
        add(heading, BorderLayout.NORTH);

        details = EvaluationDetails.forDegree(graduationViewModel, focus);
        arrow = new DisclosureButton(degree.getTitle(), false, details::setVisible);
        JLabel name = new JLabel(degree.getTitle());
        name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
        JPanel degreeRow = new JPanel();
        degreeRow.setLayout(new BoxLayout(degreeRow, BoxLayout.X_AXIS));
        degreeRow.setOpaque(false);
        degreeRow.add(arrow);
        degreeRow.add(Box.createHorizontalStrut(4));
        degreeRow.add(name);
        degreeRow.add(Box.createHorizontalStrut(14));
        GraduationProgressBar progress = GraduationProgressBar.forDegree(graduationViewModel);
        arrow.toggleOnClick(name, progress);
        degreeRow.add(progress);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(degreeRow, BorderLayout.WEST);

        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)), new EmptyBorder(8, 0, 8, 0)));
        card.add(top, BorderLayout.NORTH);
        card.add(details, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        graduationViewModel.addPropertyChangeListener(this);
        show(graduationViewModel.getState());
    }

    void check() {
        controller.execute(planId, wholePlan.isSelected());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }
        show((GraduationState) event.getNewValue());
    }

    JLabel getSummary() {
        return summary;
    }

    JRadioButton getWholePlan() {
        return wholePlan;
    }

    DisclosureButton getArrow() {
        return arrow;
    }

    EvaluationDetails getDetails() {
        return details;
    }

    private void show(GraduationState state) {
        badge.setVisible(state.getDegree() != null);
        if (state.getDegree() == null) {
            summary.setText(state.getError());
        } else {
            badge.setStatus(state.getStatus());
            summary.setText(state.getSummary());
        }
    }
}

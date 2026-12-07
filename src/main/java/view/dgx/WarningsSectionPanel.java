package view.dgx;

import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import view.CourseFocus;

/**
 * The planner's Warnings section, listing the graduation warnings about the whole plan. It's hidden when there are
 * none.
 */
final class WarningsSectionPanel extends JPanel implements PropertyChangeListener {
    private static final Color WARNING = new Color(0xB26A00);

    private final NoteList warnings;

    WarningsSectionPanel(GraduationViewModel viewModel, CourseFocus focus) {
        super(new BorderLayout(0, 4));
        warnings = new NoteList(WARNING, false, focus);
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JLabel title = new JLabel("Warnings");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);
        warnings.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)), new EmptyBorder(8, 0, 0, 0)));
        add(warnings, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
        show(viewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }
        show((GraduationState) event.getNewValue());
    }

    private void show(GraduationState state) {
        warnings.setNotes(state.getWarnings());
        setVisible(!state.getWarnings().isEmpty());
    }
}

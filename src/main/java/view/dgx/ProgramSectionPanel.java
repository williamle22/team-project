package view.dgx;

import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerProgram;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.UUID;

/** Displays selected programs by name and provides program search. */
final class ProgramSectionPanel extends JPanel implements PropertyChangeListener {
    private final UUID planId;
    private final PlanController planController;
    private final JPanel cards = new JPanel();
    private final JLabel message = new JLabel(" ");

    ProgramSectionPanel(UUID planId, AcademicPlannerViewModel programViewModel,
                        SearchProgramsViewModel searchViewModel,
                        SearchProgramsController searchController,
                        PlanController planController) {
        super(new BorderLayout(0, 4));
        this.planId = planId;
        this.planController = planController;
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        heading.setOpaque(false);
        JLabel title = new JLabel("Programs");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        heading.add(title);
        ProgramSearchBar searchBar = new ProgramSearchBar(planId, searchViewModel,
                searchController, planController);
        searchBar.setPreferredSize(new Dimension(280, 28));
        heading.add(searchBar);
        add(heading, BorderLayout.NORTH);

        cards.setOpaque(false);
        cards.setLayout(new BoxLayout(cards, BoxLayout.Y_AXIS));
        add(cards, BorderLayout.CENTER);
        message.setForeground(UIManager.getColor("Label.disabledForeground"));
        message.setFont(message.getFont().deriveFont(12f));
        message.setBorder(new EmptyBorder(2, 0, 0, 0));
        add(message, BorderLayout.SOUTH);

        programViewModel.addPropertyChangeListener(this);
        redraw(programViewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }
        redraw((AcademicPlannerState) event.getNewValue());
    }

    private void redraw(AcademicPlannerState state) {
        cards.removeAll();
        for (PlannerProgram program : state.getPrograms()) {
            JPanel card = new JPanel(new BorderLayout());
            card.setOpaque(false);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)),
                    new EmptyBorder(4, 0, 4, 0)));
            JLabel name = new JLabel(program.getName());
            name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
            card.add(name, BorderLayout.CENTER);
            JButton remove = new JButton("×");
            remove.setToolTipText("Remove " + program.getName());
            remove.getAccessibleContext().setAccessibleName("Remove " + program.getName());
            remove.setFocusable(false);
            remove.setBorderPainted(false);
            remove.setContentAreaFilled(false);
            remove.setForeground(UIManager.getColor("Label.disabledForeground"));
            remove.setMargin(new Insets(0, 4, 0, 4));
            remove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            remove.addActionListener(e -> planController.removeProgram(planId, program.getCode()));
            card.add(remove, BorderLayout.EAST);
            card.setAlignmentX(LEFT_ALIGNMENT);
            Dimension preferred = card.getPreferredSize();
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
            cards.add(card);
        }
        cards.revalidate();
        cards.repaint();
        message.setText(state.getProgramMessage().isBlank() ? " " : state.getProgramMessage());
        Dimension preferred = getPreferredSize();
        setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
    }
}

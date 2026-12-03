package view.dgx;

import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerProgram;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;
import entity.plan.ProgramStatus;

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

        JPanel heading = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        heading.setOpaque(false);
        JLabel title = new JLabel("Programs");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        heading.add(title);
        heading.add(Box.createHorizontalStrut(8));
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
        cards.add(programColumnHeader());
        for (PlannerProgram program : state.getPrograms()) {
            JPanel card = new JPanel(new GridBagLayout());
            card.setOpaque(false);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)),
                    new EmptyBorder(4, 0, 4, 0)));
            GridBagConstraints constraints = new GridBagConstraints();
            constraints.gridy = 0;
            constraints.fill = GridBagConstraints.HORIZONTAL;
            constraints.insets = new Insets(0, 0, 0, 8);
            constraints.gridx = 0;
            constraints.weightx = 0;
            JLabel code = new JLabel(program.getCode());
            code.setPreferredSize(new Dimension(125, 24));
            code.setFont(code.getFont().deriveFont(13f));
            card.add(code, constraints);

            constraints.gridx = 1;
            constraints.weightx = 1;
            JLabel name = new JLabel(program.getName());
            name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
            card.add(name, constraints);

            constraints.gridx = 2;
            constraints.weightx = 0;
            JComboBox<ProgramStatus> status = new JComboBox<>(ProgramStatus.values());
            status.setSelectedItem(program.getStatus());
            status.setPreferredSize(new Dimension(120, 26));
            status.setRenderer(new DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {
                    JLabel label = (JLabel) super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);
                    if (value instanceof ProgramStatus) label.setText(statusLabel((ProgramStatus) value));
                    return label;
                }
            });
            status.addActionListener(e -> {
                ProgramStatus selected = (ProgramStatus) status.getSelectedItem();
                if (selected != null && selected != program.getStatus()) {
                    planController.updateProgramStatus(planId, program.getCode(), selected.name());
                }
            });
            card.add(status, constraints);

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
            constraints.gridx = 3;
            constraints.insets = new Insets(0, 4, 0, 0);
            remove.setPreferredSize(new Dimension(28, 26));
            card.add(remove, constraints);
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

    private JPanel programColumnHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(2, 0, 3, 0));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 0, 8);
        constraints.gridx = 0;
        constraints.weightx = 0;
        JLabel code = columnLabel("CODE");
        code.setPreferredSize(new Dimension(125, 18));
        header.add(code, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        header.add(columnLabel("PROGRAM"), constraints);
        constraints.gridx = 2;
        constraints.weightx = 0;
        JLabel status = columnLabel("STATUS");
        status.setPreferredSize(new Dimension(120, 18));
        header.add(status, constraints);
        constraints.gridx = 3;
        constraints.insets = new Insets(0, 4, 0, 0);
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(28, 18));
        header.add(spacer, constraints);
        header.setAlignmentX(LEFT_ALIGNMENT);
        Dimension preferred = header.getPreferredSize();
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
        return header;
    }

    private static JLabel columnLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UIManager.getColor("Label.disabledForeground"));
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
        return label;
    }

    private static String statusLabel(ProgramStatus status) {
        return status == ProgramStatus.INTENDED ? "Intended" : "Enrolled";
    }
}

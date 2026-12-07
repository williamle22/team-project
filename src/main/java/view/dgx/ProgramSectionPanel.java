package view.dgx;

import entity.plan.ProgramStatus;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.dgx.PlannerProgram;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import view.CourseFocus;
import view.WrapPanel;

/** Displays selected programs by name and provides program search. */
final class ProgramSectionPanel extends JPanel implements PropertyChangeListener {
    private static final int MIN_NAME_WIDTH = 100;

    private final UUID planId;
    private final PlanController planController;
    private final GraduationViewModel graduationViewModel;
    private final CourseFocus focus;
    private final JPanel cards = new JPanel();
    private final Map<String, EvaluationDetails> details = new HashMap<>();
    private final JLabel message = new JLabel(" ");

    ProgramSectionPanel(UUID planId, AcademicPlannerViewModel programViewModel, SearchProgramsViewModel searchViewModel,
            SearchProgramsController searchController, PlanController planController,
            GraduationViewModel graduationViewModel, CourseFocus focus) {
        super(new BorderLayout(0, 4));
        this.planId = planId;
        this.planController = planController;
        this.graduationViewModel = graduationViewModel;
        this.focus = focus;
        setOpaque(false);
        setBorder(new EmptyBorder(8, 8, 6, 8));

        JPanel heading = new WrapPanel(0, 4);
        heading.setOpaque(false);
        JLabel title = new JLabel("Programs");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        heading.add(title);
        heading.add(Box.createHorizontalStrut(8));
        ProgramSearchBar searchBar = new ProgramSearchBar(planId, searchViewModel, searchController, planController);
        searchBar.setPreferredSize(new Dimension(280, 28));
        heading.add(searchBar);
        add(heading, BorderLayout.NORTH);

        cards.setOpaque(false);
        cards.setLayout(new GridBagLayout());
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
        addProgramColumnHeader();
        int row = 1;
        for (PlannerProgram program : state.getPrograms()) {
            EvaluationDetails programDetails = details.computeIfAbsent(program.getCode(),
                    code -> EvaluationDetails.forProgram(graduationViewModel, code, focus));
            DisclosureButton arrow =
                    new DisclosureButton(program.getName(), programDetails.isVisible(), programDetails::setVisible);
            addCell(arrow, 0, row, 0, true, new Insets(0, 0, 0, 4));

            JLabel code = new JLabel(program.getCode());
            code.setPreferredSize(new Dimension(125, 24));
            code.setFont(code.getFont().deriveFont(13f));
            addCell(code, 1, row, 0, true, new Insets(0, 0, 0, 8));

            JLabel name = new JLabel(program.getName());
            name.setFont(name.getFont().deriveFont(Font.PLAIN, 14f));
            addCell(name, 2, row, 1, true, new Insets(0, 0, 0, 8));

            GraduationProgressBar progress = GraduationProgressBar.forProgram(graduationViewModel, program.getCode());
            arrow.toggleOnClick(code, name, progress);
            addCell(progress, 3, row, 0, true, new Insets(0, 0, 0, 8));

            JComboBox<ProgramStatus> status = new JComboBox<>(ProgramStatus.values());
            status.setSelectedItem(program.getStatus());
            status.setPreferredSize(new Dimension(120, 26));
            status.setRenderer(new DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(
                        JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                    JLabel label =
                            (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof ProgramStatus) {
                        label.setText(statusLabel((ProgramStatus) value));
                    }
                    return label;
                }
            });
            status.addActionListener(e -> {
                ProgramStatus selected = (ProgramStatus) status.getSelectedItem();
                if (selected != null && selected != program.getStatus()) {
                    planController.updateProgramStatus(planId, program.getCode(), selected.name());
                }
            });
            addCell(status, 4, row, 0, true, new Insets(0, 0, 0, 8));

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
            remove.setPreferredSize(new Dimension(28, 26));
            addCell(remove, 5, row, 0, true, new Insets(0, 4, 0, 0));
            addDetails(programDetails, row + 1);
            row += 2;
        }
        cards.revalidate();
        cards.repaint();
        message.setText(state.getProgramMessage().isBlank() ? " " : state.getProgramMessage());
    }

    private void addDetails(EvaluationDetails programDetails, int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = row;
        constraints.gridwidth = GridBagConstraints.REMAINDER;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        cards.add(programDetails, constraints);
    }

    private void addProgramColumnHeader() {
        JLabel arrowSpacer = new JLabel();
        arrowSpacer.setPreferredSize(new Dimension(20, 18));
        addCell(arrowSpacer, 0, 0, 0, false, new Insets(2, 0, 3, 4));
        JLabel code = columnLabel("CODE");
        code.setPreferredSize(new Dimension(125, 18));
        addCell(code, 1, 0, 0, false, new Insets(2, 0, 3, 8));
        addCell(columnLabel("PROGRAM"), 2, 0, 1, false, new Insets(2, 0, 3, 8));
        JLabel progress = columnLabel("PROGRESS");
        progress.setPreferredSize(new Dimension(105, 18));
        progress.setHorizontalAlignment(SwingConstants.CENTER);
        addCell(progress, 3, 0, 0, false, new Insets(2, 0, 3, 8));
        JLabel status = columnLabel("STATUS");
        status.setPreferredSize(new Dimension(120, 18));
        status.setHorizontalAlignment(SwingConstants.CENTER);
        addCell(status, 4, 0, 0, false, new Insets(2, 0, 3, 8));
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(28, 18));
        addCell(spacer, 5, 0, 0, false, new Insets(2, 4, 3, 0));
    }

    JPanel getCards() {
        return cards;
    }

    private void addCell(
            java.awt.Component component, int column, int row, double weightx, boolean separator, Insets insets) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setOpaque(false);
        if (separator) {
            cell.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE5E5E5)), new EmptyBorder(4, 0, 4, 0)));
        }
        cell.add(component, BorderLayout.CENTER);
        Dimension size = cell.getPreferredSize();
        cell.setMinimumSize(new Dimension(weightx == 0 ? size.width : Math.min(size.width, MIN_NAME_WIDTH),
                size.height));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = row;
        constraints.weightx = weightx;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = insets;
        cards.add(cell, constraints);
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

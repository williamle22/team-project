package view.dgx;

import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.PlannerTerm;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;
import view.ScrollSettings;
import entity.term.Season;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.UUID;
import java.time.Year;
import java.time.LocalDate;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.IOException;

/** Displays plan terms and accepts dragged course codes on each term. */
public class AcademicPlannerPanel extends JPanel implements PropertyChangeListener {
    private final PlanController planController;
    private final UUID planId;
    private final JLabel message = new JLabel(" ");
    private final JPanel termsPanel = new JPanel();
    private final JPanel plannerContent = new JPanel();
    private final JPanel removeCourseDropZone = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 5));
    private final ProgramSectionPanel programSection;
    private JPanel termsSection;
    private static final int TERM_LIST_HEIGHT = 280;

    public AcademicPlannerPanel(UUID planId, AcademicPlannerViewModel viewModel, PlanController planController,
                                SearchProgramsViewModel searchProgramsViewModel,
                                SearchProgramsController searchProgramsController) {
        super(new BorderLayout(8, 8));
        this.planId = planId;
        this.planController = planController;
        this.programSection = new ProgramSectionPanel(planId, viewModel,
                searchProgramsViewModel, searchProgramsController, planController);

        JPanel header = new JPanel(new BorderLayout());
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.add(new JLabel("Academic Planner"), BorderLayout.WEST);
        JButton addTermButton = new JButton("Add Term");
        addTermButton.addActionListener(e -> showAddTermDialog());
        titleRow.add(addTermButton, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);
        header.add(message, BorderLayout.SOUTH);

        termsPanel.setLayout(new BoxLayout(termsPanel, BoxLayout.Y_AXIS));
        termsPanel.setBorder(new EmptyBorder(4, 4, 4, 4));
        plannerContent.setLayout(new BoxLayout(plannerContent, BoxLayout.Y_AXIS));
        termsSection = new JPanel(new BorderLayout(0, 0));
        JPanel termColumnHeader = columnHeader();
        JPanel termsTop = new JPanel(new BorderLayout(0, 0));
        termsTop.add(termColumnHeader, BorderLayout.NORTH);
        JLabel removeHint = new JLabel("--- Drop here to remove course ---");
        removeHint.setForeground(UIManager.getColor("Label.disabledForeground"));
        removeHint.setFont(removeHint.getFont().deriveFont(13f));
        removeCourseDropZone.add(removeHint);
        removeCourseDropZone.setOpaque(false);
        removeCourseDropZone.setBorder(BorderFactory.createLineBorder(new Color(0xC9CDD3)));
        removeCourseDropZone.setVisible(false);
        removeCourseDropZone.setTransferHandler(createRemoveCourseDropHandler());
        removeHint.setTransferHandler(removeCourseDropZone.getTransferHandler());
        termsTop.add(removeCourseDropZone, BorderLayout.SOUTH);
        termsSection.add(termsTop, BorderLayout.NORTH);
        JScrollPane termsScrollPane = new JScrollPane(termsPanel);
        termsScrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        termsScrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        termsScrollPane.getVerticalScrollBar().setUnitIncrement(ScrollSettings.UNIT_INCREMENT);
        termsScrollPane.setPreferredSize(new Dimension(700, TERM_LIST_HEIGHT));
        termsScrollPane.setMinimumSize(new Dimension(0, TERM_LIST_HEIGHT));
        termsScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, TERM_LIST_HEIGHT));
        termsSection.add(termsScrollPane, BorderLayout.CENTER);
        termsSection.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                TERM_LIST_HEIGHT + termColumnHeader.getPreferredSize().height
                        + removeCourseDropZone.getPreferredSize().height));
        plannerContent.add(termsSection);
        plannerContent.add(programSection);
        viewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
        add(header, BorderLayout.NORTH);
        add(plannerContent, BorderLayout.CENTER);
        redraw(viewModel.getState());
    }

    private void showAddTermDialog() {
        JComboBox<String> season = new JComboBox<>(new String[]{"Fall", "Winter", "Summer"});
        int currentYear = Year.now().getValue();
        Integer[] years = new Integer[13];
        for (int i = 0; i < years.length; i++) {
            years[i] = currentYear + 6 - i;
        }
        JComboBox<Integer> year = new JComboBox<>(years);
        int academicYear = LocalDate.now().getMonthValue() >= 9 ? currentYear : currentYear - 1;
        year.setSelectedItem(academicYear);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Term"));
        form.add(season);
        form.add(new JLabel("Academic year"));
        form.add(year);
        JOptionPane pane = new JOptionPane(form, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = pane.createDialog(this, "Add term");
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        Object selectedValue = pane.getValue();
        int result = selectedValue instanceof Integer ? (Integer) selectedValue : JOptionPane.CLOSED_OPTION;
        if (result == JOptionPane.OK_OPTION) {
            Season selectedSeason = Season.valueOf(((String) season.getSelectedItem()).toUpperCase());
            planController.addTerm(planId, selectedSeason.name(), (Integer) year.getSelectedItem());
        }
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
        message.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
        termsPanel.removeAll();
        for (PlannerTerm term : state.getTerms()) {
            termsPanel.add(new TermPanel(planId, term, planController, this::setCourseDragActive));
        }
        if (state.getTerms().isEmpty()) {
            JPanel emptyState = new JPanel(new GridBagLayout());
            emptyState.setOpaque(false);
            emptyState.add(new JLabel("No terms in this plan."));
            emptyState.setPreferredSize(new Dimension(700, 54));
            emptyState.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            emptyState.setAlignmentX(Component.LEFT_ALIGNMENT);
            termsPanel.add(emptyState);
        }
        termsPanel.revalidate();
        termsPanel.repaint();
    }

    private void setCourseDragActive(boolean active) {
        removeCourseDropZone.setVisible(active);
        termsSection.revalidate();
        termsSection.repaint();
    }

    private TransferHandler createRemoveCourseDropHandler() {
        return new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                String[] move = movePayload(support);
                if (move == null) return false;
                if (support.isDrop()) support.setDropAction(MOVE);
                return true;
            }

            @Override
            public boolean importData(TransferSupport support) {
                String[] move = movePayload(support);
                if (move == null) return false;
                try {
                    planController.removeCourse(planId, move[3], move[2], Integer.parseInt(move[1]));
                    return true;
                } catch (IllegalArgumentException e) {
                    return false;
                }
            }

            private String[] movePayload(TransferSupport support) {
                if (!support.isDataFlavorSupported(DataFlavor.stringFlavor)) return null;
                try {
                    String payload = ((String) support.getTransferable()
                            .getTransferData(DataFlavor.stringFlavor)).trim();
                    String[] parts = payload.split("\\|", 4);
                    if (parts.length != 4 || !parts[0].equals("MOVE") || parts[3].isBlank()) return null;
                    Integer.parseInt(parts[1]);
                    return parts;
                } catch (UnsupportedFlavorException | IOException | IllegalArgumentException e) {
                    return null;
                }
            }
        };
    }

    private JPanel columnHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE5E5E5)),
                new EmptyBorder(4, 8, 5, 8)));
        JLabel semester = new JLabel("SEMESTER");
        JLabel courses = new JLabel("COURSES", SwingConstants.CENTER);
        Color heading = UIManager.getColor("Label.disabledForeground");
        semester.setForeground(heading);
        courses.setForeground(heading);
        semester.setFont(semester.getFont().deriveFont(Font.BOLD, 15f));
        courses.setFont(courses.getFont().deriveFont(Font.BOLD, 15f));
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setPreferredSize(new Dimension(250, 30));
        left.add(semester, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);
        header.add(courses, BorderLayout.CENTER);
        JLabel spacer = new JLabel();
        spacer.setPreferredSize(new Dimension(30, 1));
        header.add(spacer, BorderLayout.EAST);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        return header;
    }
}

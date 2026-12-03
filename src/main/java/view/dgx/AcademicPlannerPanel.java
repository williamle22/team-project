package view.dgx;

import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.PlannerTerm;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.AddCourseToPlanController;
import interface_adapter.dgx.AddTermToPlanController;
import interface_adapter.dgx.RemoveTermController;
import interface_adapter.dgx.AddProgramToPlanController;
import interface_adapter.dgx.ProgramSectionViewModel;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;
import entity.term.Season;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.UUID;
import java.time.Year;
import java.time.LocalDate;

/** Displays plan terms and accepts dragged course codes on each term. */
public class AcademicPlannerPanel extends JPanel implements PropertyChangeListener {
    private final AddCourseToPlanController controller;
    private final RemoveTermController removeTermController;
    private final UUID planId;
    private final JLabel message = new JLabel(" ");
    private final JPanel termsPanel = new JPanel();
    private final JPanel plannerContent = new JPanel();
    private final ProgramSectionPanel programSection;

    public AcademicPlannerPanel(UUID planId, AcademicPlannerViewModel viewModel, AddCourseToPlanController controller,
                                AddTermToPlanController addTermController, RemoveTermController removeTermController,
                                ProgramSectionViewModel programSectionViewModel,
                                SearchProgramsViewModel searchProgramsViewModel,
                                SearchProgramsController searchProgramsController,
                                AddProgramToPlanController addProgramController) {
        super(new BorderLayout(8, 8));
        this.planId = planId;
        this.controller = controller;
        this.removeTermController = removeTermController;
        this.programSection = new ProgramSectionPanel(planId, programSectionViewModel,
                searchProgramsViewModel, searchProgramsController, addProgramController);

        JPanel header = new JPanel(new BorderLayout());
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.add(new JLabel("Academic Planner"), BorderLayout.WEST);
        JButton addTermButton = new JButton("Add Term");
        addTermButton.addActionListener(e -> showAddTermDialog(addTermController));
        titleRow.add(addTermButton, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);
        header.add(message, BorderLayout.SOUTH);

        termsPanel.setLayout(new BoxLayout(termsPanel, BoxLayout.Y_AXIS));
        termsPanel.setBorder(new EmptyBorder(4, 4, 4, 4));
        plannerContent.setLayout(new BoxLayout(plannerContent, BoxLayout.Y_AXIS));
        plannerContent.add(new JScrollPane(termsPanel));
        plannerContent.add(programSection);
        viewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(plannerContent), BorderLayout.CENTER);
        redraw(viewModel.getState());
    }

    private void showAddTermDialog(AddTermToPlanController addTermController) {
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
            addTermController.execute(planId, selectedSeason, (Integer) year.getSelectedItem());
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
        termsPanel.add(columnHeader());
        for (PlannerTerm term : state.getTerms()) {
            termsPanel.add(new TermPanel(planId, term, controller, removeTermController));
        }
        if (state.getTerms().isEmpty()) {
            termsPanel.add(new JLabel("No terms in this plan."));
        }
        Dimension preferredTermsSize = termsPanel.getPreferredSize();
        termsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
        termsPanel.revalidate();
        termsPanel.repaint();
    }

    private JPanel columnHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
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
        left.setPreferredSize(new Dimension(300, 30));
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

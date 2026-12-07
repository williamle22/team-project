package view.dgx;

import entity.degree.DegreeType;
import entity.term.Season;
import interface_adapter.check_graduation.CheckGraduationController;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.dgx.AcademicPlannerState;
import interface_adapter.dgx.AcademicPlannerViewModel;
import interface_adapter.dgx.PlanController;
import interface_adapter.search_programs.SearchProgramsController;
import interface_adapter.search_programs.SearchProgramsViewModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import view.CourseFocus;
import view.ScrollSettings;
import view.eligibility.EligibilityView;

/** Shows the planner heading, terms, and selected programs. */
public class AcademicPlannerPanel extends JPanel implements PropertyChangeListener {
    private final PlanController planController;
    private final UUID planId;
    private final JLabel message = new JLabel(" ");
    private final TermSectionPanel termSection;
    private final ProgramSectionPanel programSection;
    private final DegreeSectionPanel degreeSection;
    private final JSplitPane split;
    private boolean placed;

    /** Creates a academic planner panel. */
    public AcademicPlannerPanel(UUID planId, DegreeType degreeType, AcademicPlannerViewModel viewModel,
            PlanController planController, SearchProgramsViewModel searchProgramsViewModel,
            SearchProgramsController searchProgramsController, GraduationViewModel graduationViewModel,
            CheckGraduationController graduationController, EligibilityView eligibility, CourseFocus focus) {
        super(new BorderLayout(8, 8));
        this.planId = planId;
        this.planController = planController;
        this.termSection = new TermSectionPanel(planId, planController, eligibility, focus);
        this.degreeSection = new DegreeSectionPanel(planId, degreeType, graduationViewModel, graduationController,
                focus);
        this.programSection = new ProgramSectionPanel(planId, viewModel, searchProgramsViewModel,
                searchProgramsController, planController, graduationViewModel, focus);

        final JPanel header = new JPanel(new BorderLayout());
        JPanel titleRow = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Academic Planner");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        titleRow.add(title, BorderLayout.WEST);
        JButton addTermButton = new JButton("Add Term");
        addTermButton.addActionListener(e -> showAddTermDialog());
        titleRow.add(addTermButton, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);
        header.add(message, BorderLayout.SOUTH);

        WarningsSectionPanel warningsSection = new WarningsSectionPanel(graduationViewModel, focus);
        JScrollPane evaluation =
                new JScrollPane(new ScrollableColumn(degreeSection, programSection, warningsSection));
        evaluation.setBorder(BorderFactory.createEmptyBorder());
        evaluation.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        evaluation.getVerticalScrollBar().setUnitIncrement(ScrollSettings.UNIT_INCREMENT);
        evaluation.setMinimumSize(new Dimension(0, 1));
        split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, termSection, evaluation);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setResizeWeight(0);
        split.setContinuousLayout(true);
        split.addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, event -> keepTermsInRange());
        split.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                if (!placed && split.getHeight() > 0) {
                    placed = true;
                    split.setDividerLocation(split.getHeight() / 2);
                }
            }
        });
        viewModel.addPropertyChangeListener(this);
        setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
        add(header, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        redraw(viewModel.getState());
    }

    JSplitPane getSplit() {
        return split;
    }

    void keepTermsInRange() {
        int min = termSection.getMinimumSize().height;
        int max = Math.max(min, termSection.contentHeight());
        int location = split.getDividerLocation();
        int clamped = Math.max(min, Math.min(max, location));
        if (clamped != location) {
            split.setDividerLocation(clamped);
        }
    }

    /** Shows the eligibility view's results on each course and term. */
    public void showEligibility() {
        termSection.showEligibility();
    }

    /** Refreshes the graduation evaluation. */
    public void refreshGraduationEvaluation() {
        degreeSection.check();
    }

    private void showAddTermDialog() {
        final JComboBox<String> season = new JComboBox<>(new String[] {"Fall", "Winter", "Summer"});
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
        refreshGraduationEvaluation();
    }

    private void redraw(AcademicPlannerState state) {
        message.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
        termSection.setTerms(state.getTerms());
        if (placed) {
            keepTermsInRange();
        }
    }
}

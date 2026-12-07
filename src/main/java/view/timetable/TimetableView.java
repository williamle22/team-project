package view.timetable;

import interface_adapter.build_timetable.BuildTimetableController;
import interface_adapter.build_timetable.SectionDropdown;
import interface_adapter.build_timetable.SectionItem;
import interface_adapter.build_timetable.TermGrid;
import interface_adapter.build_timetable.TimetableState;
import interface_adapter.build_timetable.TimetableViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import view.CourseFocus;
import view.ProportionalSplitPane;
import view.eligibility.WarningList;

/**
 * Shows a plan's timetable: its warnings, a tab with a week grid for each term, and a section dropdown for each course
 * activity. Choosing a section saves it and rebuilds the timetable.
 */
public final class TimetableView extends JPanel implements PropertyChangeListener {
    private final BuildTimetableController controller;
    private final WarningList warnings = new WarningList();
    private final JProgressBar progress = new JProgressBar();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel message = new JLabel("", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel centre = new JPanel(cards);
    private final JPanel sections = new JPanel();
    private UUID planId;
    private CourseFocus focus = new CourseFocus(code -> {}, () -> {});

    /** Creates a view that shows {@code viewModel}'s current state and listens for changes. */
    public TimetableView(TimetableViewModel viewModel, BuildTimetableController controller) {
        super(new BorderLayout());
        this.controller = controller;
        progress.setIndeterminate(true);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        top.add(warnings, BorderLayout.CENTER);
        top.add(progress, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        centre.add(tabs, "grid");
        centre.add(message, "message");

        sections.setLayout(new BoxLayout(sections, BoxLayout.Y_AXIS));
        sections.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane scroll = new JScrollPane(sections) {
            @Override
            public Dimension getMinimumSize() {
                Insets insets = getInsets();
                return new Dimension(sections.getMinimumSize().width + getVerticalScrollBar().getPreferredSize().width
                        + insets.left + insets.right, 0);
            }
        };
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(new ProportionalSplitPane(centre, scroll, 0.6), BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
        redraw(viewModel.getState());
    }

    /**
     * Builds and shows the timetable for plan {@code planId}. Call it each time the view is shown, so it picks up
     * changes to the plan.
     */
    public void open(UUID planId) {
        this.planId = planId;
        controller.open(planId);
    }

    /** Selects a course in {@code focus} when the user presses one of its meetings. */
    public void setCourseFocus(CourseFocus focus) {
        this.focus = focus;
        for (Component tab : tabs.getComponents()) {
            ((WeekGrid) tab).setCourseFocus(focus);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        redraw((TimetableState) evt.getNewValue());
    }

    private void redraw(TimetableState state) {
        progress.setVisible(state.isLoading());
        warnings.setWarnings(state.getWarnings());

        if (state.getMessage().isEmpty()) {
            rebuildTabs(state.getTerms());
            cards.show(centre, "grid");
        } else {
            message.setText(state.getMessage());
            cards.show(centre, "message");
        }

        rebuildSections(state.getDropdowns(), !state.isLoading());
        revalidate();
        repaint();
    }

    private void rebuildTabs(List<TermGrid> terms) {
        int selected = tabs.getSelectedIndex();

        tabs.removeAll();
        for (TermGrid term : terms) {
            WeekGrid grid = new WeekGrid();
            grid.setGrid(term);
            grid.setCourseFocus(focus);
            tabs.addTab(term.getLabel(), grid);
        }

        if (selected >= 0 && selected < tabs.getTabCount()) {
            tabs.setSelectedIndex(selected);
        }
    }

    private void rebuildSections(List<SectionDropdown> dropdowns, boolean enabled) {
        sections.removeAll();
        UUID previous = null;

        for (SectionDropdown d : dropdowns) {
            if (!d.getPlannedCourseId().equals(previous)) {
                if (previous != null) {
                    sections.add(Box.createVerticalStrut(12));
                }
                JLabel heading = new JLabel(d.getCourseCode());
                heading.setFont(heading.getFont().deriveFont(Font.BOLD));
                heading.setAlignmentX(Component.LEFT_ALIGNMENT);
                sections.add(heading);
                previous = d.getPlannedCourseId();
            }

            JComboBox<SectionItem> box = new JComboBox<>(d.getItems().toArray(new SectionItem[0]));
            box.setSelectedIndex(d.getSelected());
            box.setEnabled(enabled);
            box.setToolTipText(d.getItems().get(d.getSelected()).getLabel());
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            Dimension natural = box.getPreferredSize();
            box.setMinimumSize(natural);
            box.setPreferredSize(new Dimension(0, natural.height));
            box.setMaximumSize(new Dimension(Integer.MAX_VALUE, natural.height));
            box.addActionListener(e -> choose(d, (SectionItem) box.getSelectedItem()));
            sections.add(Box.createVerticalStrut(4));
            sections.add(box);
        }
    }

    private void choose(SectionDropdown dropdown, SectionItem item) {
        controller.choose(
                planId, dropdown.getPlannedCourseId(), dropdown.getActivityType(), item.getCode().orElse(null));
    }
}

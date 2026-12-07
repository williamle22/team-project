package view.dgx;

import interface_adapter.check_graduation.GraduationLineView;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.check_graduation.ProgramView;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import view.CourseFocus;
import view.eligibility.StatusBadge;
import view.eligibility.StatusIcon;

/**
 * The graduation results for the degree or one program. It's hidden until the user opens it. Each line shows a status
 * icon, its text and reason, and the completed and planned courses that meet it. Multi-line text, such as enrolment
 * requirements, shows as a note that collapses.
 */
final class EvaluationDetails extends JPanel implements PropertyChangeListener {
    private static final int ICON_SIZE = 10;
    private static final int INDENT = 18;

    private final String programCode;
    private final CourseFocus focus;

    /** Creates the degree's results: its rows, the program combination, and the degree's notes. */
    static EvaluationDetails forDegree(GraduationViewModel viewModel, CourseFocus focus) {
        return new EvaluationDetails(viewModel, null, focus);
    }

    /**
     * Creates the results for program {@code programCode}: its enrolment requirements, completion requirements, and
     * notes.
     */
    static EvaluationDetails forProgram(GraduationViewModel viewModel, String programCode, CourseFocus focus) {
        return new EvaluationDetails(viewModel, Objects.requireNonNull(programCode, "programCode"), focus);
    }

    private EvaluationDetails(GraduationViewModel viewModel, String programCode, CourseFocus focus) {
        this.programCode = programCode;
        this.focus = focus;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
        setBorder(new EmptyBorder(2, 24, 6, 0));
        setVisible(false);
        viewModel.addPropertyChangeListener(this);
        show(viewModel.getState());
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(0, super.getPreferredSize().height);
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
        removeAll();
        Optional<ProgramView> program = state.getPrograms()
                                              .stream()
                                              .filter(p -> p.getCode().equals(programCode))
                                              .findFirst();
        if (state.getDegree() == null) {
            put(message(state.getError().isEmpty() ? "Not checked yet." : state.getError()));
        } else if (programCode == null) {
            addLines(state.getDegree().getChildren(), 0);
            addLine(state.getCombination(), 0, false);
            addNotes(state.getDegreeNotes());
        } else if (program.isEmpty()) {
            put(message("Not checked yet."));
        } else {
            addLine(program.get().getEnrolment(), 0, true);
            GraduationLineView completion = program.get().getCompletion();
            if (completion.getChildren().isEmpty()) {
                addLine(completion, 0, false);
            } else {
                addLines(completion.getChildren(), 0);
            }
            addNotes(program.get().getNotes());
        }
        Layouts.measureAt(this, getWidth());
        revalidate();
        repaint();
    }

    private void addLines(List<GraduationLineView> lines, int depth) {
        for (GraduationLineView line : lines) {
            addLine(line, depth, false);
        }
    }

    private void addLine(GraduationLineView line, int depth, boolean collapsible) {
        Color text = UIManager.getColor("Label.foreground");
        Color grey = UIManager.getColor("Label.disabledForeground");
        boolean note = collapsible || line.getText().contains("\n");
        WrappedText requirement = new WrappedText().add(line.getLabel() + "  ", true, text);
        if (!note) {
            requirement.add(line.getText(), false, text);
        }
        if (!line.getReason().isEmpty()) {
            requirement.add("  " + line.getReason(), false, grey);
        }
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.add(hoverable(requirement));
        if (note) {
            body.add(new ExpandableNote(line.getText(), text, false, focus));
        }
        if (!line.getMetBy().isEmpty()) {
            body.add(hoverable(new WrappedText().add("Met by: " + line.getMetBy(), false, grey)));
        }
        if (!line.getWouldBeMetBy().isEmpty()) {
            body.add(hoverable(new WrappedText().add("Would be met by: " + line.getWouldBeMetBy(), false, grey)));
        }

        JLabel icon = new JLabel(new StatusIcon(line.getStatus(), ICON_SIZE));
        icon.setVerticalAlignment(SwingConstants.TOP);
        icon.setBorder(new EmptyBorder(4, 0, 0, 0));
        icon.setToolTipText(StatusBadge.tooltipFor(line.getStatus()));
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(3, depth * INDENT, 3, 0));
        row.add(icon, BorderLayout.WEST);
        row.add(body, BorderLayout.CENTER);
        put(row);
        addLines(line.getChildren(), depth + 1);
    }

    private WrappedText hoverable(WrappedText text) {
        CourseCodeHover.install(text, focus);
        return text;
    }

    private void addNotes(List<String> notes) {
        if (notes.isEmpty()) {
            return;
        }
        JLabel heading = new JLabel("Notes");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD));
        heading.setBorder(new EmptyBorder(8, 0, 2, 0));
        put(heading);
        NoteList list = new NoteList(UIManager.getColor("Label.foreground"), true, focus);
        list.setNotes(notes);
        put(list);
    }

    private void put(JComponent component) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        add(component);
    }

    private static WrappedText message(String text) {
        return new WrappedText().add(text, false, UIManager.getColor("Label.disabledForeground"));
    }
}

package view;

import interface_adapter.view_course_details.ViewCourseDetailsRequirementBlock;
import interface_adapter.view_course_details.ViewCourseDetailsState;
import interface_adapter.view_course_details.ViewCourseDetailsViewModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * The course details panel for Use Case 3: heading, facts, sessions, description, and the prerequisites,
 * corequisites, and exclusions as readable text next to the original calendar text. If the state has an error, the
 * panel shows it instead.
 */
public final class CourseDetailsPanel extends JPanel implements PropertyChangeListener {
    private static final String DETAILS_CARD = "details";
    private static final String MESSAGE_CARD = "message";

    private final ViewCourseDetailsViewModel viewModel;

    private final JTextArea heading = wrappedText();
    private final JTextArea facts = wrappedText();
    private final JTextArea sessions = wrappedText();
    private final JTextArea description = wrappedText();
    private final JPanel requirements = new JPanel();
    private final JLabel message = new JLabel("Select a course to see its details.", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JScrollPane scroll;
    private final JButton evaluationsButton = new JButton("Evaluations");
    private Consumer<String> onShowEvaluations = code -> { };

    /**
     * Creates the panel and listens to the view model.
     *
     * @param viewModel the course details view model
     */
    public CourseDetailsPanel(ViewCourseDetailsViewModel viewModel) {
        super(new BorderLayout());
        this.viewModel = viewModel;

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, heading.getFont().getSize2D() + 4f));

        requirements.setLayout(new BoxLayout(requirements, BoxLayout.Y_AXIS));
        requirements.setAlignmentX(Component.LEFT_ALIGNMENT);

        evaluationsButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        evaluationsButton.addActionListener(
                e -> onShowEvaluations.accept(viewModel.getState().getCourseCode()));

        WidthTrackingPanel details = new WidthTrackingPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(heading);
        details.add(Box.createVerticalStrut(4));
        details.add(facts);
        details.add(sessions);
        details.add(evaluationsButton);
        details.add(Box.createVerticalStrut(8));
        details.add(description);
        details.add(Box.createVerticalStrut(8));
        details.add(requirements);
        details.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        scroll = new JScrollPane(details);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        content.add(scroll, DETAILS_CARD);
        content.add(message, MESSAGE_CARD);
        cards.show(content, MESSAGE_CARD);

        setPreferredSize(new Dimension(420, 0));
        add(content, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
    }

    /** Replaces the details with a prompt to select a course. */
    public void clear() {
        message.setText("Select a course to see its details.");
        cards.show(content, MESSAGE_CARD);
    }

    /**
     * Sets what happens when the Evaluations button is clicked.
     *
     * @param onShowEvaluations receives the code of the course being shown
     */
    public void setOnShowEvaluations(Consumer<String> onShowEvaluations) {
        this.onShowEvaluations = onShowEvaluations;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        redraw(viewModel.getState());
    }

    private void redraw(ViewCourseDetailsState state) {
        if (!state.getError().isEmpty()) {
            message.setText(state.getError());
            cards.show(content, MESSAGE_CARD);
            return;
        }

        heading.setText(state.getHeading());
        facts.setText(state.getFacts());
        sessions.setText(state.getSessions());
        description.setText(state.getDescription());

        requirements.removeAll();
        for (ViewCourseDetailsRequirementBlock block : state.getRequirements()) {
            requirements.add(blockPanel(block));
            requirements.add(Box.createVerticalStrut(8));
        }
        requirements.revalidate();
        requirements.repaint();

        cards.show(content, DETAILS_CARD);
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(new Point(0, 0)));
    }

    private static JPanel blockPanel(ViewCourseDetailsRequirementBlock block) {
        JLabel title = new JLabel(block.getTitle());
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea readable = wrappedText();
        readable.setText(block.getReadable());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(readable);

        if (!block.getCalendarText().isEmpty()) {
            JTextArea calendar = wrappedText();
            calendar.setFont(calendar.getFont().deriveFont(calendar.getFont().getSize2D() - 1f));
            calendar.setForeground(UIManager.getColor("Label.disabledForeground"));
            calendar.setText(block.getCalendarText());
            panel.add(calendar);
        }
        return panel;
    }

    private static JTextArea wrappedText() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        return area;
    }

    /**
     * A panel that matches the scroll pane's width, so wrapped text wraps instead of scrolling sideways.
     */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
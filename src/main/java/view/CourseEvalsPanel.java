package view;

import interface_adapter.view_course_evals.ViewCourseEvalsState;
import interface_adapter.view_course_evals.ViewCourseEvalsViewModel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The course evaluations panel for Use Case 4: the heading and overview, then a table of questions and a table of
 * sections. If the state has a message, the panel shows it instead of the tables.
 */
public final class CourseEvalsPanel extends JPanel implements PropertyChangeListener {
    private static final String TABLES_CARD = "tables";
    private static final String MESSAGE_CARD = "message";

    private final ViewCourseEvalsViewModel viewModel;

    private final JLabel heading = new JLabel();
    private final JLabel overview = new JLabel();
    private final DefaultTableModel itemsModel = readOnlyModel("Question", "Average");
    private final DefaultTableModel sectionsModel =
            readOnlyModel("Term", "Section", "Instructor", "Responses", "Recommend");
    private final JLabel message = new JLabel("", SwingConstants.CENTER);
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public CourseEvalsPanel(ViewCourseEvalsViewModel viewModel) {
        super(new BorderLayout(0, 8));
        this.viewModel = viewModel;

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, heading.getFont().getSize2D() + 4f));

        JPanel top = new JPanel(new GridLayout(0, 1));
        top.add(heading);
        top.add(overview);

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 8));
        tables.add(titled("Questions", new JTable(itemsModel)));
        tables.add(titled("Sections", new JTable(sectionsModel)));

        content.add(tables, TABLES_CARD);
        content.add(message, MESSAGE_CARD);
        cards.show(content, MESSAGE_CARD);

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        viewModel.addPropertyChangeListener(this);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        redraw(viewModel.getState());
    }

    private void redraw(ViewCourseEvalsState state) {
        heading.setText(state.getHeading());
        overview.setText(state.getOverview());

        if (!state.getMessage().isEmpty()) {
            message.setText(state.getMessage());
            cards.show(content, MESSAGE_CARD);
            return;
        }

        fill(itemsModel, state.getItems());
        fill(sectionsModel, state.getSections());
        cards.show(content, TABLES_CARD);
    }

    private static void fill(DefaultTableModel model, List<List<String>> rows) {
        model.setRowCount(0);
        for (List<String> row : rows) {
            model.addRow(row.toArray());
        }
    }

    private static JScrollPane titled(String title, JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        return scroll;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
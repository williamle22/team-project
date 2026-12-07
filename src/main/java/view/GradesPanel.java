package view;

import interface_adapter.record_grades.GradeRow;
import interface_adapter.record_grades.GradesState;
import interface_adapter.record_grades.GradesViewModel;
import interface_adapter.record_grades.RecordGradesController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;

public class GradesPanel extends JPanel implements PropertyChangeListener {
    private static final String[] COLUMNS = {"Course", "Term", "Grade", "Letter", "CR/NCR"};
    private static final int COL_COURSE = 0;
    private static final int COL_TERM = 1;
    private static final int COL_GRADE = 2;
    private static final int COL_LETTER = 3;
    private static final int COL_CR_NCR = 4;

    private final GradesViewModel viewModel;
    private final RecordGradesController controller;
    private final GradesTableModel tableModel = new GradesTableModel();
    private final JLabel summaryLabel = new JLabel(" ");
    private final JLabel errorLabel = new JLabel(" ");
    private final JTable table;

    private UUID currentPlanId;

    public GradesPanel(GradesViewModel viewModel, RecordGradesController controller) {
        super(new BorderLayout(8, 8));
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
        this.controller = Objects.requireNonNull(controller, "controller");

        setBorder(new EmptyBorder(8, 8, 8, 8));

        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD));
        errorLabel.setForeground(new Color(180, 30, 30));

        JPanel header = new JPanel(new BorderLayout(4, 4));
        header.add(summaryLabel, BorderLayout.NORTH);
        header.add(errorLabel, BorderLayout.SOUTH);

        this.table = new JTable(tableModel);
        this.table.setRowHeight(24);
        this.table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        this.viewModel.addPropertyChangeListener(this);
        applyState(viewModel.getState());
    }

    /** Selects a course in {@code focus} when the user presses its row. */
    public void setCourseFocus(CourseFocus focus) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                if (row >= 0) {
                    String code = (String) tableModel.getValueAt(row, COL_COURSE);
                    focus.activate(table, code, code, table::clearSelection);
                }
            }
        });
    }

    JTable getTable() {
        return table;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(evt));
            return;
        }
        applyState(viewModel.getState());
    }

    private void applyState(GradesState state) {
        if (state == null) {
            return;
        }
        if (table.isEditing() && table.getCellEditor() != null) {
            table.getCellEditor().cancelCellEditing();
        }
        this.currentPlanId = state.getPlanId();
        summaryLabel.setText(state.getSummary() == null || state.getSummary().isBlank() ? " " : state.getSummary());
        errorLabel.setText(state.getError() == null ? " " : (state.getError().isBlank() ? " " : state.getError()));
        tableModel.setRows(state.getRows());
    }

    private final class GradesTableModel extends AbstractTableModel {
        private List<GradeRow> rows = new ArrayList<>();

        void setRows(List<GradeRow> newRows) {
            this.rows = newRows == null ? new ArrayList<>() : new ArrayList<>(newRows);
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == COL_CR_NCR) {
                return Boolean.class;
            }
            return String.class;
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex == COL_GRADE || columnIndex == COL_CR_NCR;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            GradeRow row = rows.get(rowIndex);
            switch (columnIndex) {
                case COL_COURSE:
                    return row.getCode();
                case COL_TERM:
                    return row.getTerm();
                case COL_GRADE:
                    return row.getGrade();
                case COL_LETTER:
                    return row.getLetter();
                case COL_CR_NCR:
                    return row.isCrNcr();
                default:
                    return "";
            }
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            if (currentPlanId == null || rowIndex < 0 || rowIndex >= rows.size()) {
                return;
            }
            GradeRow row = rows.get(rowIndex);
            if (columnIndex == COL_GRADE) {
                String text = aValue == null ? "" : String.valueOf(aValue);
                controller.recordGrade(currentPlanId, row.getId(), text);
            } else if (columnIndex == COL_CR_NCR && aValue instanceof Boolean) {
                controller.setCrNcr(currentPlanId, row.getId(), (Boolean) aValue);
            }
        }
    }
}

package view;

import interface_adapter.record_grades.GradeRow;
import interface_adapter.record_grades.GradesState;
import interface_adapter.record_grades.GradesViewModel;
import interface_adapter.record_grades.RecordGradesController;
import org.junit.jupiter.api.Test;
import use_case.record_grades.RecordGradesInputBoundary;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.JTable;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GradesPanelTest {
    private final List<String> shown = new ArrayList<>();
    private final CourseFocus focus = new CourseFocus(shown::add, () -> shown.add("(cleared)"));

    private GradesPanel panel() {
        GradesViewModel viewModel = new GradesViewModel();
        GradesState state = new GradesState();
        state.setPlanId(UUID.randomUUID());
        state.setRows(List.of(new GradeRow(UUID.randomUUID(), "CSC108H1", "Fall 2026", "80", "A-", false),
                new GradeRow(UUID.randomUUID(), "CSC148H1", "Winter 2027", "", "", false)));
        viewModel.setState(state);
        GradesPanel panel = new GradesPanel(viewModel, new RecordGradesController(new RecordGradesInputBoundary() {
            @Override
            public void show(UUID planId) {
            }

            @Override
            public void recordGrade(UUID planId, UUID courseId, String grade) {
            }

            @Override
            public void setCrNcr(UUID planId, UUID courseId, boolean crNcr) {
            }
        }));
        panel.setCourseFocus(focus);
        return panel;
    }

    private static void press(JTable table, int y) {
        MouseListener[] listeners = table.getMouseListeners();
        listeners[listeners.length - 1].mousePressed(
                new MouseEvent(table, MouseEvent.MOUSE_PRESSED, 0, 0, 5, y, 1, false, MouseEvent.BUTTON1));
    }

    @Test
    void pressingARowShowsItsCourse() {
        JTable table = panel().getTable();

        press(table, 24 + 5);

        assertEquals(List.of("CSC148H1"), shown);
    }

    @Test
    void pressingBelowTheRowsShowsNothing() {
        JTable table = panel().getTable();

        press(table, 500);

        assertEquals(List.of(), shown);
    }

    @Test
    void deactivatingClearsTheSelectedRow() {
        JTable table = panel().getTable();
        press(table, 5);
        table.setRowSelectionInterval(0, 0);

        focus.deactivate();

        assertEquals(-1, table.getSelectedRow());
    }
}

package view;

import interface_adapter.search_courses.SearchCoursesController;
import interface_adapter.search_courses.SearchCoursesState;
import interface_adapter.search_courses.SearchCoursesViewModel;
import interface_adapter.search_courses.SearchResultRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

class SearchPanelTest {
    private static final List<String> CODES = List.of("CSC108H1", "CSC148H1", "MAT137Y1");

    private final SearchCoursesViewModel viewModel = new SearchCoursesViewModel();
    private final List<String> selected = new ArrayList<>();
    private final List<String> unfilled = new ArrayList<>();
    private SearchPanel panel;

    @BeforeEach
    void setUp() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "JList drag support needs a display");
        SwingUtilities.invokeAndWait(() -> {
            panel = new SearchPanel(viewModel, new SearchCoursesController(input -> {
                SearchCoursesState state = new SearchCoursesState();
                state.setResults(CODES.stream()
                                      .map(code -> new SearchResultRow(code, "A title", "0.5", "UTSG"))
                                      .collect(Collectors.toList()));
                viewModel.setState(state);
                viewModel.firePropertyChanged();
            }));
            panel.setOnCourseSelected(selected::add);
            panel.getQuery().setText("MAT");
        });
    }

    private void show(String code) throws Exception {
        SwingUtilities.invokeAndWait(() -> panel.showCourse(code, () -> unfilled.add(code)));
    }

    @Test
    void showingACourseFillsTheSearchAndSelectsIt() throws Exception {
        show("CSC148H1");

        assertEquals("CSC148H1", panel.getQuery().getText());
        assertEquals("CSC148H1", panel.getList().getSelectedValue().getCode());
        assertEquals(List.of("CSC148H1"), selected);
        assertEquals(List.of(), unfilled);
    }

    @Test
    void clearingTheSelectionRestoresTheSearch() throws Exception {
        show("CSC148H1");

        SwingUtilities.invokeAndWait(panel::clearSelection);

        assertEquals("MAT", panel.getQuery().getText());
        assertNull(panel.getList().getSelectedValue());
        assertEquals(List.of("CSC148H1"), unfilled);
    }

    @Test
    void showingAnotherCourseReplacesTheFirst() throws Exception {
        show("CSC148H1");
        show("CSC108H1");
        SwingUtilities.invokeAndWait(panel::clearSelection);

        assertEquals(List.of("CSC148H1", "CSC108H1"), unfilled);
        assertEquals("MAT", panel.getQuery().getText());
    }

    @Test
    void choosingAnotherResultOrTypingKeepsTheSearch() throws Exception {
        show("CSC148H1");
        SwingUtilities.invokeAndWait(() -> panel.getList().setSelectedIndex(0));
        SwingUtilities.invokeAndWait(panel::clearSelection);

        assertEquals("CSC148H1", panel.getQuery().getText());

        show("MAT137Y1");
        SwingUtilities.invokeAndWait(() -> panel.getQuery().setText("PHL"));
        SwingUtilities.invokeAndWait(panel::clearSelection);

        assertEquals("PHL", panel.getQuery().getText());
        assertEquals(List.of("CSC148H1", "MAT137Y1"), unfilled);
    }

    @Test
    void unknownCoursesLeaveTheSearchAlone() throws Exception {
        show("ECE419H1");

        assertEquals("MAT", panel.getQuery().getText());
        assertNull(panel.getList().getSelectedValue());
        assertEquals(List.of("ECE419H1"), unfilled);
    }
}

package interface_adapter.record_grades;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.record_grades.CourseGradeData;
import use_case.record_grades.GradesOutputData;

import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RecordGradesPresenterTest {

    private GradesViewModel viewModel;
    private RecordGradesPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new GradesViewModel();
        presenter = new RecordGradesPresenter(viewModel);
    }

    @Test
    void prepareSuccessViewFormatsSummaryWithCgpaAndCredits() {
        UUID planId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        CourseGradeData course = new CourseGradeData(courseId, "CSC207H1", "2026 Fall", 78, "B+", false);
        GradesOutputData outputData = new GradesOutputData(
                planId, List.of(course), OptionalDouble.of(3.42), 7.5
        );

        presenter.prepareSuccessView(outputData);

        GradesState state = viewModel.getState();
        assertEquals(planId, state.getPlanId());
        assertEquals(1, state.getRows().size());
        GradeRow row = state.getRows().get(0);
        assertEquals(courseId, row.getId());
        assertEquals("CSC207H1", row.getCode());
        assertEquals("2026 Fall", row.getTerm());
        assertEquals("78", row.getGrade());
        assertEquals("B+", row.getLetter());
        assertFalse(row.isCrNcr());
        assertEquals("CGPA 3.42 · 7.5 credits completed", state.getSummary());
        assertEquals("", state.getError());
    }

    @Test
    void prepareSuccessViewFormatsDashWhenCgpaIsEmptyAndEmptyGradeString() {
        UUID planId = UUID.randomUUID();
        CourseGradeData ungraded = new CourseGradeData(
                UUID.randomUUID(), "CSC236H1", "2027 Winter", null, "", true
        );
        GradesOutputData outputData = new GradesOutputData(
                planId, List.of(ungraded), OptionalDouble.empty(), 0.0
        );

        presenter.prepareSuccessView(outputData);

        GradesState state = viewModel.getState();
        assertEquals(planId, state.getPlanId());
        assertEquals("", state.getRows().get(0).getGrade());
        assertEquals("", state.getRows().get(0).getLetter());
        assertTrue(state.getRows().get(0).isCrNcr());
        assertEquals("CGPA - · 0.0 credits completed", state.getSummary());
        assertEquals("", state.getError());
    }

    @Test
    void prepareFailViewKeepsPreviousRowsAndSummaryWhileSettingError() {
        UUID planId = UUID.randomUUID();
        CourseGradeData initialCourse = new CourseGradeData(
                UUID.randomUUID(), "MAT224H1", "2026 Fall", 85, "A", false
        );
        presenter.prepareSuccessView(
                new GradesOutputData(planId, List.of(initialCourse), OptionalDouble.of(4.0), 0.5)
        );
        GradesState beforeFail = viewModel.getState();

        presenter.prepareFailView("Enter a whole number from 0 to 100.");
        GradesState afterFail = viewModel.getState();

        assertNotSame(beforeFail, afterFail);
        assertEquals(beforeFail.getPlanId(), afterFail.getPlanId());
        assertEquals(beforeFail.getRows(), afterFail.getRows());
        assertEquals(beforeFail.getSummary(), afterFail.getSummary());
        assertEquals("Enter a whole number from 0 to 100.", afterFail.getError());
    }

    @Test
    void prepareFailViewHandlesNullCurrentState() {
        viewModel.setState(null);

        presenter.prepareFailView("Plan not found.");

        GradesState state = viewModel.getState();
        assertNotNull(state);
        assertEquals("Plan not found.", state.getError());
    }
}

package interface_adapter.build_timetable;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimetableViewModelTest {
    @Test
    void startsWithEmptyState() {
        TimetableViewModel viewModel = new TimetableViewModel();

        assertEquals("timetable", viewModel.getViewName());
        assertEquals(new TimetableState(), viewModel.getState());
    }
}

package interface_adapter.record_grades;

import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GradesViewModelTest {

    @Test
    void initialStateSetStateAndPropertyChangeNotificationWork() {
        GradesViewModel viewModel = new GradesViewModel();
        assertNotNull(viewModel.getState());

        List<PropertyChangeEvent> events = new ArrayList<>();
        viewModel.addPropertyChangeListener(events::add);

        GradesState nextState = new GradesState();
        nextState.setPlanId(UUID.randomUUID());
        nextState.setSummary("CGPA 3.85 · 2.0 credits completed");

        viewModel.setState(nextState);
        assertSame(nextState, viewModel.getState());

        viewModel.firePropertyChanged();
        assertEquals(1, events.size());
        assertEquals(GradesViewModel.STATE_PROPERTY, events.get(0).getPropertyName());
        assertSame(nextState, events.get(0).getNewValue());
    }
}

package interface_adapter.import_export_plans;

import org.junit.jupiter.api.Test;
import use_case.import_export_plans.ImportExportPlansOutputData;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ImportExportPresenterTest {

    @Test
    void constructorRejectsNullViewModel() {
        assertThrows(NullPointerException.class, () -> new ImportExportPlansPresenter(null));
    }

    @Test
    void prepareSuccessViewRejectsNullOutputData() {
        ImportExportPlansPresenter presenter =
                new ImportExportPlansPresenter(new ImportExportPlansViewModel());

        assertThrows(NullPointerException.class, () -> presenter.prepareSuccessView(null));
    }

    @Test
    void prepareSuccessViewForExportSetsMessageAndClearsImportedPlanId() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter presenter = new ImportExportPlansPresenter(viewModel);
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/exports/cs_plan.json");

        presenter.prepareSuccessView(
                new ImportExportPlansOutputData(planId, "CS Plan", filePath, "EXPORT", false)
        );

        ImportExportPlansState state = viewModel.getState();
        assertEquals("Exported CS Plan to cs_plan.json.", state.getMessage());
        assertNull(state.getImportedPlanId());
    }

    @Test
    void prepareSuccessViewForExportHandlesPathWithNullFileName() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter presenter = new ImportExportPlansPresenter(viewModel);
        UUID planId = UUID.randomUUID();
        Path rootPath = Path.of("/");

        presenter.prepareSuccessView(
                new ImportExportPlansOutputData(planId, "Root Plan", rootPath, "export", false)
        );

        assertEquals("Exported Root Plan to /.", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getImportedPlanId());
    }

    @Test
    void prepareSuccessViewForImportWithoutDuplicateId() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter presenter = new ImportExportPlansPresenter(viewModel);
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/import.json");

        presenter.prepareSuccessView(
                new ImportExportPlansOutputData(planId, "Math Plan", filePath, "import", false)
        );

        ImportExportPlansState state = viewModel.getState();
        assertEquals("Imported Math Plan.", state.getMessage());
        assertEquals(planId, state.getImportedPlanId());
    }

    @Test
    void prepareSuccessViewForImportWithDuplicateIdAppendsNote() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter presenter = new ImportExportPlansPresenter(viewModel);
        UUID planId = UUID.randomUUID();
        Path filePath = Path.of("/tmp/import.json");

        presenter.prepareSuccessView(
                new ImportExportPlansOutputData(planId, "Math Plan", filePath, "import", true)
        );

        ImportExportPlansState state = viewModel.getState();
        assertTrue(state.getMessage().startsWith("Imported Math Plan."));
        assertTrue(state.getMessage().contains("same id as a saved plan"));
        assertEquals(planId, state.getImportedPlanId());
    }

    @Test
    void prepareFailViewSetsErrorMessageAndNullPlanId() {
        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        ImportExportPlansPresenter presenter = new ImportExportPlansPresenter(viewModel);

        presenter.prepareFailView("Invalid JSON format");
        assertEquals("Invalid JSON format", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getImportedPlanId());

        presenter.prepareFailView(null);
        assertEquals("", viewModel.getState().getMessage());
        assertNull(viewModel.getState().getImportedPlanId());
    }

    @Test
    void stateAndViewModelHandleDefaultsListenersAndNullValidation() {
        ImportExportPlansState defaultState = new ImportExportPlansState();
        assertEquals("", defaultState.getMessage());
        assertNull(defaultState.getImportedPlanId());

        ImportExportPlansState nullMessageState = new ImportExportPlansState(null, null);
        assertEquals("", nullMessageState.getMessage());

        ImportExportPlansViewModel viewModel = new ImportExportPlansViewModel();
        AtomicInteger events = new AtomicInteger();
        var listener = (java.beans.PropertyChangeListener) evt -> {
            if (ImportExportPlansViewModel.STATE_PROPERTY.equals(evt.getPropertyName())) {
                events.incrementAndGet();
            }
        };

        viewModel.addPropertyChangeListener(listener);
        viewModel.setState(new ImportExportPlansState("Updated", null));
        assertEquals(1, events.get());

        viewModel.removePropertyChangeListener(listener);
        viewModel.setState(new ImportExportPlansState("After remove", null));
        assertEquals(1, events.get());

        assertThrows(NullPointerException.class, () -> viewModel.setState(null));
    }
}
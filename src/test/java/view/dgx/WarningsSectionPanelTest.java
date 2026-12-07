package view.dgx;

import interface_adapter.check_graduation.GraduationViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static view.dgx.GraduationViews.publish;
import static view.dgx.GraduationViews.state;
import static view.dgx.GraduationViews.texts;

class WarningsSectionPanelTest {
    private final GraduationViewModel viewModel = new GraduationViewModel();
    private final WarningsSectionPanel section = new WarningsSectionPanel(viewModel, GraduationViews.FOCUS);

    @Test
    void hiddenWithoutWarnings() throws Exception {
        assertFalse(section.isVisible());

        publish(viewModel, state(List.of(), List.of(), List.of(), List.of("degree note")));

        assertFalse(section.isVisible());
    }

    @Test
    void listsEveryWarning() throws Exception {
        List<String> warnings = List.of("MAT1** is an unspecified transfer credit",
                "XYZ101H1 isn't in the current calendar");

        publish(viewModel, state(List.of(), List.of(), warnings, List.of()));

        assertTrue(section.isVisible());
        assertEquals(warnings, texts(section));
    }
}

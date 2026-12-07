package view.eligibility;

import org.junit.jupiter.api.Test;

import java.awt.BorderLayout;
import java.awt.event.ComponentEvent;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarningListTest {

    @Test
    void escapesHtml() {
        assertEquals("a &lt;b&gt; &amp; c", WarningList.escape("a <b> & c"));
    }

    @Test
    void showsOneLinePerWarning() {
        assertEquals("• a\n• b < c", WarningList.text(List.of("a", "b < c")));
    }

    @Test
    void tooltipHasABoldHeadingThenOneLinePerWarning() {
        assertEquals("<html><b>Missing CSC108H1</b><br>• a<br>• b &lt; c</html>",
                WarningList.tooltip("Missing CSC108H1", List.of("a", "b < c")));
    }

    @Test
    void tooltipPutsDetailsBeforeTheBullets() {
        assertEquals("<html><b>1 of 3 requirements not met</b><br>Prerequisite: CSC110Y1 (70% or higher)"
                        + "<br>• Not offered in Summer</html>",
                WarningList.tooltip("1 of 3 requirements not met", List.of("Prerequisite: CSC110Y1 (70% or higher)"),
                        List.of("Not offered in Summer")));
    }

    @Test
    void longTooltipsWrap() {
        String prerequisite = "Prerequisite: CSC148H1/ CSC111H1, and CSC165H1/ CSC240H1/ (MAT137Y1, MAT223H1)";

        assertEquals("<html><body style='width: 360px'><b>1 of 3 requirements not met</b><br>" + prerequisite
                + "</html>", WarningList.tooltip("1 of 3 requirements not met", List.of(prerequisite), List.of()));
    }

    @Test
    void tooltipSkipsAnEmptyHeading() {
        assertEquals("<html>• a</html>", WarningList.tooltip("", List.of("a")));
        assertEquals("<html><b>Requirements met</b></html>", WarningList.tooltip("Requirements met", List.of()));
    }

    @Test
    void showsNothingForNoWarnings() {
        assertEquals("", WarningList.text(List.of()));
    }

    @Test
    void hiddenWhenEmpty() {
        WarningList list = new WarningList();

        list.setWarnings(List.of("CSC108H1 appears 2 times (retake?)"));
        assertTrue(list.isVisible());

        list.setWarnings(List.of());
        assertFalse(list.isVisible());
    }

    @Test
    void relaysOutParentWhenResized() throws Exception {
        WarningList list = new WarningList();
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(list, BorderLayout.NORTH);
        panel.addNotify();
        panel.setSize(500, 500);
        panel.validate();
        SwingUtilities.invokeAndWait(() -> { });
        panel.validate();
        assertTrue(panel.isValid());

        ComponentEvent resized = new ComponentEvent(list, ComponentEvent.COMPONENT_RESIZED);
        SwingUtilities.invokeAndWait(() -> list.dispatchEvent(resized));

        assertFalse(panel.isValid());
    }

    @Test
    void canShrinkBelowItsCurrentWidth() {
        WarningList list = new WarningList();
        list.setWarnings(List.of("a long warning that wraps ".repeat(10)));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(list, BorderLayout.NORTH);
        panel.addNotify();

        panel.setSize(800, 500);
        panel.validate();

        assertEquals(0, list.getMinimumSize().width);
    }
}

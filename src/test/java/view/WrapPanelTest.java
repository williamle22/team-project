package view;

import org.junit.jupiter.api.Test;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ComponentEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WrapPanelTest {

    private static JLabel box(int width) {
        JLabel box = new JLabel();
        box.setPreferredSize(new Dimension(width, 20));
        return box;
    }

    private static WrapPanel threeBoxes() {
        WrapPanel panel = new WrapPanel(5, 5);
        panel.add(box(100));
        panel.add(box(100));
        panel.add(box(100));
        return panel;
    }

    @Test
    void prefersOneRowBeforeLayout() {
        assertEquals(new Dimension(320, 30), threeBoxes().getPreferredSize());
    }

    @Test
    void staysOneRowWhenWideEnough() {
        WrapPanel panel = threeBoxes();

        panel.setSize(1000, 30);

        assertEquals(30, panel.getPreferredSize().height);
    }

    @Test
    void growsTallerWhenNarrowed() {
        WrapPanel panel = threeBoxes();

        panel.setSize(150, 30);

        assertEquals(80, panel.getPreferredSize().height);
    }

    @Test
    void preferredHeightFitsTheRowsFlowLayoutMakes() {
        WrapPanel panel = threeBoxes();

        panel.setSize(210, 1000);
        panel.doLayout();

        assertEquals(5, panel.getComponent(1).getY());
        Component last = panel.getComponent(2);
        assertEquals(30, last.getY());
        assertEquals(last.getY() + last.getHeight() + 5, panel.getPreferredSize().height);
    }

    @Test
    void minimumWidthFitsTheWidestChild() {
        WrapPanel panel = threeBoxes();
        panel.add(box(160));

        assertEquals(170, panel.getMinimumSize().width);
    }

    @Test
    void ignoresHiddenChildren() {
        WrapPanel panel = threeBoxes();
        JLabel hidden = box(500);
        hidden.setVisible(false);
        panel.add(hidden);

        assertEquals(110, panel.getMinimumSize().width);
        assertEquals(30, panel.getPreferredSize().height);
    }

    @Test
    void relaysOutParentWhenResized() throws Exception {
        WrapPanel panel = threeBoxes();
        JPanel parent = new JPanel(new BorderLayout());
        parent.add(panel, BorderLayout.NORTH);
        parent.addNotify();
        parent.setSize(500, 500);
        parent.validate();
        SwingUtilities.invokeAndWait(() -> { });
        parent.validate();
        assertTrue(parent.isValid());

        ComponentEvent resized = new ComponentEvent(panel, ComponentEvent.COMPONENT_RESIZED);
        SwingUtilities.invokeAndWait(() -> panel.dispatchEvent(resized));

        assertFalse(parent.isValid());
    }
}

package view;

import org.junit.jupiter.api.Test;

import javax.swing.JLabel;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProportionalSplitPaneTest {

    private static ProportionalSplitPane layOut(ProportionalSplitPane split, int width) {
        split.setSize(width, 100);
        split.doLayout();
        return split;
    }

    private static int proportional(ProportionalSplitPane split, double proportion) {
        return (int) ((split.getWidth() - split.getDividerSize()) * proportion);
    }

    @Test
    void setsResizeWeight() {
        assertEquals(0.25, new ProportionalSplitPane(0.25).getResizeWeight());
    }

    @Test
    void holdsBothComponents() {
        JPanel left = new JPanel();
        JPanel right = new JPanel();

        ProportionalSplitPane split = new ProportionalSplitPane(left, right, 0.5);

        assertSame(left, split.getLeftComponent());
        assertSame(right, split.getRightComponent());
    }

    @Test
    void placesDividerAtProportionOnFirstLayout() {
        ProportionalSplitPane split = layOut(new ProportionalSplitPane(new JPanel(), new JPanel(), 0.25), 1000);

        assertEquals(proportional(split, 0.25), split.getDividerLocation());
    }

    @Test
    void waitsForAWidthBeforePlacingTheDivider() {
        ProportionalSplitPane split = new ProportionalSplitPane(new JPanel(), new JPanel(), 0.25);
        split.doLayout();

        layOut(split, 1000);

        assertEquals(proportional(split, 0.25), split.getDividerLocation());
    }

    @Test
    void keepsDraggedDividerOnLaterLayouts() {
        ProportionalSplitPane split = layOut(new ProportionalSplitPane(new JPanel(), new JPanel(), 0.25), 1000);

        split.setDividerLocation(500);
        split.doLayout();

        assertEquals(500, split.getDividerLocation());
    }

    @Test
    void keepsLeftContentAtItsMinimumWidth() {
        ProportionalSplitPane split =
                layOut(new ProportionalSplitPane(new JLabel("x".repeat(100)), new JPanel(), 0.1), 1000);

        assertTrue(split.getMinimumDividerLocation() > proportional(split, 0.1));
        assertEquals(split.getMinimumDividerLocation(), split.getDividerLocation());
    }

    @Test
    void keepsRightContentAtItsMinimumWidth() {
        ProportionalSplitPane split =
                layOut(new ProportionalSplitPane(new JPanel(), new JLabel("y".repeat(100)), 0.9), 1000);

        assertTrue(split.getMaximumDividerLocation() < proportional(split, 0.9));
        assertEquals(split.getMaximumDividerLocation(), split.getDividerLocation());
    }

    @Test
    void movesDividerBackWhenContentGrows() {
        JLabel left = new JLabel("x");
        ProportionalSplitPane split = layOut(new ProportionalSplitPane(left, new JPanel(), 0.1), 1000);

        left.setText("x".repeat(100));
        split.doLayout();

        assertEquals(split.getMinimumDividerLocation(), split.getDividerLocation());
    }
}

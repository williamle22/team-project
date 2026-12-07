package view;

import java.awt.Component;
import javax.swing.JSplitPane;

/**
 * A horizontal split pane whose divider starts at {@code proportion} of its width, and which gives each side that share
 * of any change in width. The divider stays within the components' minimum sizes.
 */
public class ProportionalSplitPane extends JSplitPane {
    private final double proportion;
    private boolean placed;

    /** Creates a split pane with no components. */
    public ProportionalSplitPane(double proportion) {
        super(JSplitPane.HORIZONTAL_SPLIT);
        this.proportion = proportion;
        setResizeWeight(proportion);
    }

    /** Creates a split pane with {@code left} and {@code right}. */
    public ProportionalSplitPane(Component left, Component right, double proportion) {
        this(proportion);
        setLeftComponent(left);
        setRightComponent(right);
    }

    @Override
    public void doLayout() {
        if (!placed && getWidth() > 0) {
            setDividerLocation((int) ((getWidth() - getDividerSize()) * proportion));
            placed = true;
        }
        int location = getDividerLocation();
        int allowed = Math.max(getMinimumDividerLocation(), Math.min(location, getMaximumDividerLocation()));
        if (allowed != location) {
            setDividerLocation(allowed);
        }
        super.doLayout();
    }
}

package view;

import java.awt.Component;
import javax.swing.JSplitPane;

public class ProportionalSplitPane extends JSplitPane {
    private final double proportion;
    private boolean placed;

    public ProportionalSplitPane(double proportion) {
        super(JSplitPane.HORIZONTAL_SPLIT);
        this.proportion = proportion;
        setResizeWeight(proportion);
    }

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

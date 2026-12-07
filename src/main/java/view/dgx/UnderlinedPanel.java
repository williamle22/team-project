package view.dgx;

import java.awt.Color;
import java.awt.LayoutManager;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;
import javax.swing.border.EmptyBorder;
import view.eligibility.StatusBadge;
import view.eligibility.WarningList;

/**
 * A panel with a line under its contents. With warnings, the line is thicker and orange, and holding the pointer over
 * it shows the warnings.
 */
class UnderlinedPanel extends JPanel {
    private static final Color LINE = new Color(0xE5E5E5);

    private final int top;
    private final int side;
    private final int bottom;
    private String tooltip;

    UnderlinedPanel(LayoutManager layout, int top, int side, int bottom) {
        super(layout);
        this.top = top;
        this.side = side;
        this.bottom = bottom;
        ToolTipManager.sharedInstance().registerComponent(this);
        setWarnings(List.of());
    }

    void setWarnings(List<String> warnings) {
        int line = warnings.isEmpty() ? 1 : 2;
        Color colour = warnings.isEmpty() ? LINE : StatusBadge.colourFor("review");
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, line, 0, colour),
                new EmptyBorder(top, side, bottom + 1 - line, side)));
        tooltip = warnings.isEmpty() ? null : WarningList.tooltip("", warnings);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        return event.getY() >= getHeight() - getInsets().bottom ? tooltip : null;
    }
}

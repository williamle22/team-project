package view;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JPanel;

/**
 * A left-aligned flow panel whose components wrap onto new rows. Its preferred height fits every row at its current
 * width.
 */
public final class WrapPanel extends JPanel {
    /** Creates an empty panel with {@code hgap} pixels between components and {@code vgap} pixels between rows. */
    public WrapPanel(int hgap, int vgap) {
        super(new FlowLayout(FlowLayout.LEFT, hgap, vgap));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                revalidate();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension oneRow = super.getPreferredSize();
        return new Dimension(oneRow.width, heightAt(getWidth() > 0 ? getWidth() : oneRow.width));
    }

    @Override
    public Dimension getMinimumSize() {
        FlowLayout layout = (FlowLayout) getLayout();
        Insets insets = getInsets();
        int widest = 0;
        for (Component c : getComponents()) {
            if (c.isVisible()) {
                widest = Math.max(widest, c.getPreferredSize().width);
            }
        }
        return new Dimension(widest + insets.left + insets.right + 2 * layout.getHgap(), getPreferredSize().height);
    }

    private int heightAt(int width) {
        FlowLayout layout = (FlowLayout) getLayout();
        Insets insets = getInsets();
        int maxWidth = width - insets.left - insets.right - 2 * layout.getHgap();
        int x = 0;
        int rowHeight = 0;
        int height = 0;
        for (Component c : getComponents()) {
            if (!c.isVisible()) {
                continue;
            }
            Dimension d = c.getPreferredSize();
            if (x > 0 && x + d.width > maxWidth) {
                height += rowHeight + layout.getVgap();
                x = 0;
                rowHeight = 0;
            }
            x += (x > 0 ? layout.getHgap() : 0) + d.width;
            rowHeight = Math.max(rowHeight, d.height);
        }
        return insets.top + insets.bottom + 2 * layout.getVgap() + height + rowHeight;
    }
}

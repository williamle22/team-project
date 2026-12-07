package view.dgx;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JButton;

/** An arrow button that expands or collapses a section, and passes the new state to {@code changed}. */
final class DisclosureButton extends JButton {
    private final String name;
    private boolean expanded;

    DisclosureButton(String name, boolean expanded, Consumer<Boolean> changed) {
        this.name = name;
        setFocusable(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setMargin(new Insets(0, 0, 0, 0));
        setPreferredSize(new Dimension(20, 20));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setExpanded(expanded);
        addActionListener(e -> {
            setExpanded(!this.expanded);
            changed.accept(this.expanded);
        });
    }

    /** Makes a click on any of {@code targets} toggle the section too. */
    void toggleOnClick(Component... targets) {
        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                doClick();
            }
        };
        for (Component target : targets) {
            target.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            target.addMouseListener(click);
        }
    }

    boolean isExpanded() {
        return expanded;
    }

    private void setExpanded(boolean expanded) {
        this.expanded = expanded;
        setText(expanded ? "▾" : "▸");
        String action = (expanded ? "Hide" : "Show") + " requirements for " + name;
        setToolTipText(action);
        getAccessibleContext().setAccessibleName(action);
    }
}

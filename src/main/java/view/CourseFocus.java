package view;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public final class CourseFocus {
    private final Consumer<String> showDetails;
    private final Runnable clearDetails;
    private final List<Component> ignored = new ArrayList<>();
    private Component owner;
    private Object key;
    private Runnable onDeactivate = () -> {};
    private BiConsumer<String, Runnable> picker = (code, onUnpick) -> {};

    public CourseFocus(Consumer<String> showDetails, Runnable clearDetails) {
        this.showDetails = showDetails;
        this.clearDetails = clearDetails;
    }

    public void install() {
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == MouseEvent.MOUSE_PRESSED) {
                pressed(((MouseEvent) e).getComponent());
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    public void ignore(Component area) {
        ignored.add(area);
    }

    public void setPicker(BiConsumer<String, Runnable> picker) {
        this.picker = picker;
    }

    public void pick(String code, Runnable onUnpick) {
        picker.accept(code, onUnpick);
    }

    public void hover(String code) {
        if (owner == null) {
            showDetails.accept(code);
        }
    }

    public void unhover() {
        if (owner == null) {
            clearDetails.run();
        }
    }

    public void activate(Component owner, Object key, String code, Runnable onDeactivate) {
        if (this.owner != owner) {
            deactivate();
        }
        this.owner = owner;
        this.key = key;
        this.onDeactivate = onDeactivate;
        showDetails.accept(code);
    }

    public boolean isActive(Object key) {
        return owner != null && Objects.equals(this.key, key);
    }

    public void reattach(Component owner, Runnable onDeactivate) {
        this.owner = owner;
        this.onDeactivate = onDeactivate;
    }

    public void deactivate() {
        if (owner == null) {
            return;
        }
        owner = null;
        key = null;
        Runnable callback = onDeactivate;
        onDeactivate = () -> {};
        callback.run();
        clearDetails.run();
    }

    void pressed(Component target) {
        if (owner == null || target != null && (inside(target, owner) || ignored.stream().anyMatch(
                area -> inside(target, area)))) {
            return;
        }
        deactivate();
    }

    private static boolean inside(Component target, Component area) {
        return SwingUtilities.isDescendingFrom(target, area);
    }
}

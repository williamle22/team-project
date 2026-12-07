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

/**
 * Tracks the one course selected across the app's views, and shows its details. While no course is selected, pointing
 * to a course shows its details. Pressing outside the view that holds the selection clears it, except in an area given
 * to {@link #ignore}.
 */
public final class CourseFocus {
    private final Consumer<String> showDetails;
    private final Runnable clearDetails;
    private final List<Component> ignored = new ArrayList<>();
    private Component owner;
    private Object key;
    private Runnable onDeactivate = () -> {};
    private BiConsumer<String, Runnable> picker = (code, onUnpick) -> {};

    /**
     * Creates a focus that shows a course's details with {@code showDetails}, and clears them with
     * {@code clearDetails}.
     */
    public CourseFocus(Consumer<String> showDetails, Runnable clearDetails) {
        this.showDetails = showDetails;
        this.clearDetails = clearDetails;
    }

    /** Starts listening for mouse presses anywhere in the app. Call it once, after building the views. */
    public void install() {
        Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
            if (e.getID() == MouseEvent.MOUSE_PRESSED) {
                pressed(((MouseEvent) e).getComponent());
            }
        }, AWTEvent.MOUSE_EVENT_MASK);
    }

    /** Keeps the selection when the user presses inside {@code area}, such as the details panel. */
    public void ignore(Component area) {
        ignored.add(area);
    }

    /** Sets what {@link #pick} does. The picker receives the course code, and a callback to run when the pick ends. */
    public void setPicker(BiConsumer<String, Runnable> picker) {
        this.picker = picker;
    }

    /** Picks course {@code code}, for example to select it in search. {@code onUnpick} runs when the pick ends. */
    public void pick(String code, Runnable onUnpick) {
        picker.accept(code, onUnpick);
    }

    /** Shows the details of course {@code code}, unless a course is selected. */
    public void hover(String code) {
        if (owner == null) {
            showDetails.accept(code);
        }
    }

    /** Clears the details, unless a course is selected. */
    public void unhover() {
        if (owner == null) {
            clearDetails.run();
        }
    }

    /**
     * Selects course {@code code} in {@code owner} and shows its details, after clearing another view's selection.
     * {@code key} identifies the selection, such as a planned course ID, and {@code onDeactivate} runs when the
     * selection clears.
     */
    public void activate(Component owner, Object key, String code, Runnable onDeactivate) {
        if (this.owner != owner) {
            deactivate();
        }
        this.owner = owner;
        this.key = key;
        this.onDeactivate = onDeactivate;
        showDetails.accept(code);
    }

    /** Returns true if a course is selected and its key is {@code key}. */
    public boolean isActive(Object key) {
        return owner != null && Objects.equals(this.key, key);
    }

    /**
     * Moves the selection to {@code owner} without clearing it. A view calls it after rebuilding the component that
     * holds the selection.
     */
    public void reattach(Component owner, Runnable onDeactivate) {
        this.owner = owner;
        this.onDeactivate = onDeactivate;
    }

    /** Clears the selection and the details. It does nothing if no course is selected. */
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

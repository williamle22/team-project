package view.dgx;

import java.awt.Component;
import java.awt.Container;

/** Layout helpers for panels that rebuild their contents. */
final class Layouts {
    private Layouts() {}

    /**
     * Lays out {@code container} at {@code width}, so wrapped text reports its real height on the next layout. Call it
     * after rebuilding a container's children. Otherwise, new text measures as one line, and the scroll position can
     * jump. It does nothing if {@code width} isn't positive.
     */
    static void measureAt(Container container, int width) {
        if (width > 0) {
            container.setSize(width, Short.MAX_VALUE);
            layOutAll(container);
            invalidateAll(container);
        }
    }

    private static void layOutAll(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) {
                layOutAll((Container) child);
            }
        }
    }

    private static void invalidateAll(Component component) {
        component.invalidate();
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                invalidateAll(child);
            }
        }
    }
}

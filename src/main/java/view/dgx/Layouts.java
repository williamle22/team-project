package view.dgx;

import java.awt.Component;
import java.awt.Container;

final class Layouts {
    private Layouts() {}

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

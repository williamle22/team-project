package view.dgx;

import org.junit.jupiter.api.Test;

import java.awt.Cursor;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DisclosureButtonTest {
    @Test
    void clickingTheRowTextToggles() {
        List<Boolean> changes = new ArrayList<>();
        DisclosureButton arrow = new DisclosureButton("CS Major", false, changes::add);
        JLabel name = new JLabel("Computer Science Major");

        arrow.toggleOnClick(name);
        for (MouseListener l : name.getMouseListeners()) {
            l.mouseClicked(new MouseEvent(name, MouseEvent.MOUSE_CLICKED, 0, 0, 1, 1, 1, false));
        }

        assertTrue(arrow.isExpanded());
        assertEquals(List.of(true), changes);
        assertEquals(Cursor.HAND_CURSOR, name.getCursor().getType());
        assertEquals("Hide requirements for CS Major", arrow.getToolTipText());
    }
}

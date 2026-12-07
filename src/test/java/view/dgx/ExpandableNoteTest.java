package view.dgx;

import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpandableNoteTest {
    private static ExpandableNote laidOut(String text) {
        ExpandableNote note = new ExpandableNote(text, Color.BLACK, true, GraduationViews.FOCUS);
        note.setSize(200, 1000);
        note.doLayout();
        return note;
    }

    @Test
    void shortNotesHaveNoToggle() {
        assertFalse(laidOut("A short note.").getToggle().isVisible());
    }

    @Test
    void longNotesShowThreeLinesUntilExpanded() {
        ExpandableNote note = laidOut("Students must ensure they have enough credits. ".repeat(20));
        int collapsed = note.getPreferredSize().height;

        assertTrue(note.getToggle().isVisible());
        assertEquals("Show more", note.getToggle().getText());

        note.getToggle().doClick();

        assertEquals("Show less", note.getToggle().getText());
        assertTrue(note.getPreferredSize().height > collapsed);

        note.getToggle().doClick();

        assertEquals("Show more", note.getToggle().getText());
        assertEquals(collapsed, note.getPreferredSize().height);
    }
}

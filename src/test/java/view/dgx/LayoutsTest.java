package view.dgx;

import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutsTest {
    private static final List<String> NOTES = List.of("Students must ensure they have enough credits. ".repeat(3));

    @Test
    void rebuiltNotesMeasureWrappedStraightAway() {
        NoteList sized = new NoteList(Color.BLACK, false, GraduationViews.FOCUS);
        sized.setSize(300, 100);
        sized.setNotes(NOTES);
        NoteList unsized = new NoteList(Color.BLACK, false, GraduationViews.FOCUS);
        unsized.setNotes(NOTES);

        assertTrue(sized.getPreferredSize().height > unsized.getPreferredSize().height);
    }
}

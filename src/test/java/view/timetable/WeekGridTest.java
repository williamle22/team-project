package view.timetable;

import interface_adapter.build_timetable.GridBlock;
import interface_adapter.build_timetable.TermGrid;
import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.FontMetrics;
import java.util.List;
import javax.swing.JPanel;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WeekGridTest {
    private static final int GUTTER = 48;
    private static final int HEADER = 24;
    private static final int PADDING = 10;

    private static GridBlock block(int day, int start, int end, String title) {
        return new GridBlock(day, start, end, title, "MP", null, 0, false);
    }

    private static WeekGrid grid(GridBlock... blocks) {
        WeekGrid grid = new WeekGrid();
        grid.setGrid(new TermGrid("Fall 2026", List.of(blocks)));
        new JPanel().add(grid);
        return grid;
    }

    private static FontMetrics bold(WeekGrid grid) {
        return grid.getFontMetrics(grid.getFont().deriveFont(Font.BOLD));
    }

    @Test
    void emptyGridNeedsOnlyTheGutterAndEightHours() {
        WeekGrid grid = grid();

        assertEquals(GUTTER, grid.getMinimumSize().width);
        assertEquals(HEADER + 8 * (bold(grid).getHeight() * 3 + PADDING), grid.getMinimumSize().height);
    }

    @Test
    void fitsTheWidestWordOfABlock() {
        WeekGrid grid = grid(block(0, 600, 660, "CSC148H1 LEC0101"));

        int word = Math.max(bold(grid).stringWidth("CSC148H1"), bold(grid).stringWidth("LEC0101"));
        assertEquals(GUTTER + 5 * (word + PADDING), grid.getMinimumSize().width);
    }

    @Test
    void doublesTheColumnForOverlappingMeetings() {
        int single = grid(block(0, 600, 660, "CSC148H1 LEC0101")).getMinimumSize().width - GUTTER;

        WeekGrid overlapping = grid(block(0, 600, 660, "CSC148H1 LEC0101"), block(0, 630, 690, "CSC148H1 LEC0101"));

        assertEquals(2 * single, overlapping.getMinimumSize().width - GUTTER);
    }

    @Test
    void addsRowsForMeetingsOutsideNineToFive() {
        WeekGrid grid = grid(block(0, 8 * 60, 9 * 60, "CSC148H1 LEC0101"));

        assertEquals(HEADER + 9 * (bold(grid).getHeight() * 3 + PADDING), grid.getMinimumSize().height);
    }
}

package view.timetable;

import interface_adapter.build_timetable.GridBlock;
import interface_adapter.build_timetable.TermGrid;
import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import view.CourseFocus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WeekGridTest {
    private static final int GUTTER = 48;
    private static final int HEADER = 24;
    private static final int PADDING = 10;
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/494470";

    private final List<String> shown = new ArrayList<>();
    private final List<String> opened = new ArrayList<>();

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

    private WeekGrid clickable(String mapUrl) {
        WeekGrid grid = grid(new GridBlock(0, 600, 720, "CSC148H1 LEC0101", "BA 1130", mapUrl, 0, false));
        grid.setSize(GUTTER + 5 * 140, 500);
        grid.setCourseFocus(new CourseFocus(shown::add, () -> shown.add("(cleared)")));
        grid.setMapOpener(opened::add);
        return grid;
    }

    private static int locationY(WeekGrid grid) {
        int blockTop = (int) (HEADER + 60 * (500 - HEADER) / 480.0);
        return blockTop + 2 + 2 * bold(grid).getHeight() + 2;
    }

    private static MouseEvent at(WeekGrid grid, int id, int y) {
        return new MouseEvent(grid, id, 0, 0, GUTTER + 8, y, 1, false, MouseEvent.BUTTON1);
    }

    private static void press(WeekGrid grid, int x, int y) {
        for (MouseListener l : grid.getMouseListeners()) {
            l.mousePressed(new MouseEvent(grid, MouseEvent.MOUSE_PRESSED, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
        }
    }

    @Test
    void locationLinksToTheMap() {
        WeekGrid grid = clickable(MAP);

        assertEquals("Open in the campus map", grid.getToolTipText(at(grid, MouseEvent.MOUSE_MOVED, locationY(grid))));
        assertEquals("CSC148H1 LEC0101, BA 1130", grid.getToolTipText(at(grid, MouseEvent.MOUSE_MOVED, 95)));
        assertNull(grid.getToolTipText(at(grid, MouseEvent.MOUSE_MOVED, 10)));
    }

    @Test
    void locationWithoutAMapIsPlainText() {
        WeekGrid grid = clickable(null);

        assertEquals("CSC148H1 LEC0101, BA 1130",
                grid.getToolTipText(at(grid, MouseEvent.MOUSE_MOVED, locationY(grid))));
        press(grid, GUTTER + 8, locationY(grid));
        assertEquals(List.of(), opened);
        assertEquals(List.of("CSC148H1"), shown);
    }

    @Test
    void pressingTheLocationOpensTheMapOnly() {
        WeekGrid grid = clickable(MAP);

        press(grid, GUTTER + 8, locationY(grid));

        assertEquals(List.of(MAP), opened);
        assertEquals(List.of(), shown);
        assertEquals(-1, grid.getActive());
    }

    @Test
    void pressingABlockShowsItsCourseUntilAnEmptySpotIsPressed() {
        WeekGrid grid = clickable(MAP);

        press(grid, GUTTER + 8, 95);

        assertEquals(List.of("CSC148H1"), shown);
        assertEquals(0, grid.getActive());

        press(grid, GUTTER + 300, 400);

        assertEquals(-1, grid.getActive());
    }

    @Test
    void newMeetingsClearTheActiveBlock() {
        WeekGrid grid = clickable(MAP);
        press(grid, GUTTER + 8, 95);

        grid.setGrid(new TermGrid("Fall 2026", List.of()));

        assertEquals(-1, grid.getActive());
    }
}

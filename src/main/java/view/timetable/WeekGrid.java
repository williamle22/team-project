package view.timetable;

import interface_adapter.build_timetable.GridBlock;
import interface_adapter.build_timetable.TermGrid;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import view.CourseFocus;

/**
 * Draws one term's meetings on a Monday-to-Friday grid. The grid shows 9:00-17:00, and grows to fit earlier or later
 * meetings. Overlapping meetings sit side by side, with a red outline if they conflict. Clicking a meeting selects its
 * course, and clicking its location opens the building on the campus map. It doesn't show weekend meetings.
 */
public final class WeekGrid extends JComponent {
    private static final Color[] PALETTE = {new Color(0x90CAF9), new Color(0xA5D6A7), new Color(0xFFCC80),
            new Color(0xCE93D8), new Color(0x80CBC4), new Color(0xF48FB1), new Color(0xE6EE9C), new Color(0xBCAAA4)};
    private static final Color CONFLICT = new Color(0xC62828);
    private static final Color BLOCK_TEXT = new Color(0x212121);
    private static final Color LINK = new Color(0x1A5FB4);
    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};
    private static final int GUTTER = 48;
    private static final int HEADER = 24;
    private static final int BLOCK_PADDING = 10;

    private TermGrid grid = new TermGrid("", List.of());
    private int[] lane = new int[0];
    private int[] laneCount = new int[0];
    private CourseFocus focus = new CourseFocus(code -> {}, () -> {});
    private Consumer<String> mapOpener = WeekGrid::openMap;
    private int active = -1;

    /** Creates a grid with no meetings. */
    public WeekGrid() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                press(e.getPoint());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(linkAt(e.getPoint()).isPresent() ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        ToolTipManager.sharedInstance().registerComponent(this);
    }

    public void setCourseFocus(CourseFocus focus) {
        this.focus = focus;
    }

    void setMapOpener(Consumer<String> mapOpener) {
        this.mapOpener = mapOpener;
    }

    int getActive() {
        return active;
    }

    /** Shows the meetings in {@code grid}. */
    public void setGrid(TermGrid grid) {
        this.grid = grid;
        active = -1;
        assignLanes();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(700, 500);
    }

    @Override
    public Dimension getMinimumSize() {
        FontMetrics fm = getFontMetrics(getFont().deriveFont(Font.BOLD));
        int column = 0;
        for (int i = 0; i < grid.getBlocks().size(); i++) {
            GridBlock block = grid.getBlocks().get(i);
            int text = fm.stringWidth(block.getSubtitle());
            for (String word : block.getTitle().split(" ")) {
                text = Math.max(text, fm.stringWidth(word));
            }
            column = Math.max(column, (text + BLOCK_PADDING) * laneCount[i]);
        }
        int hour = fm.getHeight() * 3 + BLOCK_PADDING;
        return new Dimension(GUTTER + 5 * column, HEADER + (lastHour() - firstHour()) * hour);
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (linkAt(e.getPoint()).isPresent()) {
            return "Open in the campus map";
        }
        int index = indexAt(e.getPoint());
        if (index < 0) {
            return null;
        }
        GridBlock b = grid.getBlocks().get(index);
        return b.getTitle() + (b.getSubtitle().isEmpty() ? "" : ", " + b.getSubtitle());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        paintLines(g2);
        for (int i = 0; i < grid.getBlocks().size(); i++) {
            if (grid.getBlocks().get(i).getDay() <= 4) {
                paintBlock(g2, i);
            }
        }

        g2.dispose();
    }

    private void paintLines(Graphics2D g2) {
        int first = firstHour();
        int last = lastHour();
        double columnWidth = (getWidth() - GUTTER) / 5.0;
        double pixelsPerHour = (getHeight() - HEADER) / (double) (last - first);

        g2.setColor(UIManager.getColor("Separator.foreground"));
        for (int h = first; h <= last; h++) {
            int y = Math.min((int) Math.round(HEADER + (h - first) * pixelsPerHour), getHeight() - 1);
            g2.drawLine(GUTTER, y, getWidth(), y);
        }
        for (int d = 0; d <= 5; d++) {
            int x = Math.min((int) Math.round(GUTTER + d * columnWidth), getWidth() - 1);
            g2.drawLine(x, HEADER, x, getHeight());
        }

        g2.setColor(UIManager.getColor("Label.foreground"));
        FontMetrics fm = g2.getFontMetrics();
        for (int h = first; h < last; h++) {
            int y = (int) Math.round(HEADER + (h - first) * pixelsPerHour) + fm.getAscent() + 2;
            g2.drawString(h + ":00", 4, y);
        }
        int dayBaseline = (HEADER - fm.getHeight()) / 2 + fm.getAscent();
        for (int d = 0; d < 5; d++) {
            int x = (int) Math.round(GUTTER + d * columnWidth + (columnWidth - fm.stringWidth(DAYS[d])) / 2);
            g2.drawString(DAYS[d], x, dayBaseline);
        }
    }

    private void paintBlock(Graphics2D g2, int index) {
        GridBlock block = grid.getBlocks().get(index);
        RoundRectangle2D shape = bounds(index);

        g2.setColor(PALETTE[block.getColour() % PALETTE.length]);
        g2.fill(shape);
        if (block.isConflicting() || index == active) {
            g2.setColor(block.isConflicting() ? CONFLICT : BLOCK_TEXT);
            g2.setStroke(new BasicStroke(index == active ? 3 : 2));
            g2.draw(shape);
        }

        Graphics2D text = (Graphics2D) g2.create();
        text.clip(shape);
        text.setColor(BLOCK_TEXT);
        text.setFont(getFont().deriveFont(Font.BOLD));
        FontMetrics fm = text.getFontMetrics();
        int x = (int) shape.getX() + 4;
        int y = (int) shape.getY() + 2 + fm.getAscent();
        for (String word : block.getTitle().split(" ")) {
            text.drawString(word, x, y);
            y += fm.getHeight();
        }

        Rectangle location = locationBounds(index);
        text.setFont(getFont().deriveFont(Font.PLAIN));
        int baseline = location.y + text.getFontMetrics().getAscent();
        if (block.getMapUrl().isPresent()) {
            text.setColor(LINK);
            text.drawLine(location.x, baseline + 1, location.x + location.width, baseline + 1);
        }
        text.drawString(block.getSubtitle(), location.x, baseline);
        text.dispose();
    }

    private int firstHour() {
        return grid.getBlocks().stream().mapToInt(b -> b.getStartMinute() / 60).reduce(9, Math::min);
    }

    private int lastHour() {
        return grid.getBlocks().stream().mapToInt(b -> (b.getEndMinute() + 59) / 60).reduce(17, Math::max);
    }

    private void assignLanes() {
        List<GridBlock> blocks = grid.getBlocks();
        lane = new int[blocks.size()];
        laneCount = new int[blocks.size()];
        List<Integer> order = IntStream.range(0, blocks.size())
                                      .boxed()
                                      .sorted(Comparator.<Integer>comparingInt(i -> blocks.get(i).getDay())
                                                      .thenComparingInt(i -> blocks.get(i).getStartMinute()))
                                      .collect(Collectors.toList());

        List<Integer> cluster = new ArrayList<>();
        List<Integer> laneEnds = new ArrayList<>();
        int day = -1;
        int end = 0;
        for (int i : order) {
            GridBlock block = blocks.get(i);
            if (block.getDay() != day || block.getStartMinute() >= end) {
                cluster = new ArrayList<>();
                laneEnds = new ArrayList<>();
                day = block.getDay();
                end = 0;
            }

            int l = 0;
            while (l < laneEnds.size() && laneEnds.get(l) > block.getStartMinute()) {
                l++;
            }
            if (l == laneEnds.size()) {
                laneEnds.add(block.getEndMinute());
            } else {
                laneEnds.set(l, block.getEndMinute());
            }
            lane[i] = l;

            cluster.add(i);
            end = Math.max(end, block.getEndMinute());
            for (int k : cluster) {
                laneCount[k] = laneEnds.size();
            }
        }
    }

    private RoundRectangle2D bounds(int index) {
        GridBlock block = grid.getBlocks().get(index);
        double columnWidth = (getWidth() - GUTTER) / 5.0;
        double laneWidth = columnWidth / laneCount[index];
        double pixelsPerMin = (getHeight() - HEADER) / ((lastHour() - firstHour()) * 60.0);
        double x = GUTTER + block.getDay() * columnWidth + lane[index] * laneWidth + 2;
        double width = laneWidth - 4;
        double y = HEADER + (block.getStartMinute() - firstHour() * 60) * pixelsPerMin;
        double height = (block.getEndMinute() - block.getStartMinute()) * pixelsPerMin;

        return new RoundRectangle2D.Double(x, y, width, height, 8, 8);
    }

    private Rectangle locationBounds(int index) {
        GridBlock block = grid.getBlocks().get(index);
        RoundRectangle2D shape = bounds(index);
        FontMetrics bold = getFontMetrics(getFont().deriveFont(Font.BOLD));
        FontMetrics plain = getFontMetrics(getFont().deriveFont(Font.PLAIN));
        int top = (int) shape.getY() + 2 + bold.getHeight() * block.getTitle().split(" ").length;
        return new Rectangle((int) shape.getX() + 4, top, plain.stringWidth(block.getSubtitle()), plain.getHeight());
    }

    private Optional<String> linkAt(Point point) {
        int index = indexAt(point);
        if (index < 0 || !locationBounds(index).intersection(bounds(index).getBounds()).contains(point)) {
            return Optional.empty();
        }
        return grid.getBlocks().get(index).getMapUrl();
    }

    private void press(Point point) {
        Optional<String> link = linkAt(point);
        if (link.isPresent()) {
            mapOpener.accept(link.get());
            return;
        }
        int index = indexAt(point);
        if (index < 0) {
            focus.deactivate();
            return;
        }
        active = index;
        String code = grid.getBlocks().get(index).getCourseCode();
        focus.activate(this, code, code, () -> {
            active = -1;
            repaint();
        });
        repaint();
    }

    private int indexAt(Point point) {
        for (int i = grid.getBlocks().size() - 1; i >= 0; i--) {
            if (bounds(i).contains(point)) {
                return i;
            }
        }

        return -1;
    }

    private static void openMap(String url) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

package interface_adapter.build_timetable;

import java.util.Objects;
import java.util.Optional;

/**
 * One meeting on a week grid. {@code day} runs from 0 for Monday to 6 for Sunday, and times are minutes after midnight.
 * {@code colour} is an index into the view's palette, and is the same for every block of a course.
 */
public final class GridBlock {
    private final int day;
    private final int startMinute;
    private final int endMinute;
    private final String title;
    private final String subtitle;
    private final String mapUrl;
    private final int colour;
    private final boolean conflicting;

    /** Creates a block. {@code mapUrl} is {@code null} when there's no campus map link. */
    public GridBlock(int day, int startMinute, int endMinute, String title, String subtitle, String mapUrl, int colour,
            boolean conflicting) {
        this.day = day;
        this.startMinute = startMinute;
        this.endMinute = endMinute;
        this.title = Objects.requireNonNull(title, "title");
        this.subtitle = Objects.requireNonNull(subtitle, "subtitle");
        this.mapUrl = mapUrl;
        this.colour = colour;
        this.conflicting = conflicting;
    }

    public int getDay() {
        return day;
    }

    public int getStartMinute() {
        return startMinute;
    }

    public int getEndMinute() {
        return endMinute;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    /** Returns the course code, which is the first word of the title. */
    public String getCourseCode() {
        int space = title.indexOf(' ');
        return space < 0 ? title : title.substring(0, space);
    }

    public Optional<String> getMapUrl() {
        return Optional.ofNullable(mapUrl);
    }

    public int getColour() {
        return colour;
    }

    public boolean isConflicting() {
        return conflicting;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GridBlock)) {
            return false;
        }
        GridBlock that = (GridBlock) o;
        return day == that.day && startMinute == that.startMinute && endMinute == that.endMinute
                && colour == that.colour && conflicting == that.conflicting && title.equals(that.title)
                && subtitle.equals(that.subtitle) && Objects.equals(mapUrl, that.mapUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, startMinute, endMinute, title, subtitle, mapUrl, colour, conflicting);
    }

    @Override
    public String toString() {
        return "GridBlock{" + title + ", day " + day + ", " + startMinute + "-" + endMinute + ", " + subtitle
                + (mapUrl == null ? "" : " (" + mapUrl + ")") + ", colour " + colour
                + (conflicting ? ", conflicting" : "") + "}";
    }
}

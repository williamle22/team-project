package use_case.build_timetable;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

/**
 * One weekly meeting, ready for display. {@code activityType} is a value such as {@code LEC}, and {@code conflicting}
 * is true if the meeting overlaps another chosen meeting in the same term.
 */
public final class MeetingBlock {
    private final String courseCode;
    private final String activityCode;
    private final String activityType;
    private final DayOfWeek day;
    private final LocalTime start;
    private final LocalTime end;
    private final String location;
    private final String mapUrl;
    private final boolean conflicting;

    /**
     * Creates a meeting. {@code location} is {@code null} if the meeting has no location, and {@code mapUrl} is
     * {@code null} if it has no map link.
     */
    public MeetingBlock(String courseCode, String activityCode, String activityType, DayOfWeek day, LocalTime start,
                        LocalTime end, String location, String mapUrl, boolean conflicting) {
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.activityCode = Objects.requireNonNull(activityCode, "activityCode");
        this.activityType = Objects.requireNonNull(activityType, "activityType");
        this.day = Objects.requireNonNull(day, "day");
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        this.location = location;
        this.mapUrl = mapUrl;
        this.conflicting = conflicting;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getActivityCode() {
        return activityCode;
    }

    public String getActivityType() {
        return activityType;
    }

    public DayOfWeek getDay() {
        return day;
    }

    public LocalTime getStart() {
        return start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public Optional<String> getLocation() {
        return Optional.ofNullable(location);
    }

    public Optional<String> getMapUrl() {
        return Optional.ofNullable(mapUrl);
    }

    public boolean isConflicting() {
        return conflicting;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MeetingBlock)) {
            return false;
        }
        MeetingBlock that = (MeetingBlock) o;
        return courseCode.equals(that.courseCode) && activityCode.equals(that.activityCode)
                && activityType.equals(that.activityType) && day == that.day && start.equals(that.start)
                && end.equals(that.end) && Objects.equals(location, that.location)
                && Objects.equals(mapUrl, that.mapUrl) && conflicting == that.conflicting;
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, activityCode, activityType, day, start, end, location, mapUrl, conflicting);
    }

    @Override
    public String toString() {
        return "MeetingBlock{" + courseCode + " " + activityCode + " (" + activityType + "), " + day + " " + start
                + "-" + end + ", location=" + location + ", mapUrl=" + mapUrl + ", conflicting=" + conflicting + "}";
    }
}

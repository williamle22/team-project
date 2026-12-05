package use_case.build_timetable;

import java.util.List;
import java.util.Objects;

/**
 * One term's chosen meetings, and a sentence for each pair that overlaps, such as "CSC110Y1 LEC0101 and CHM135H1
 * LEC0201 overlap on Monday at 11:00".
 */
public final class TermTimetable {
    private final String termLabel;
    private final List<MeetingBlock> meetings;
    private final List<String> conflicts;

    /** Creates one term's timetable. */
    public TermTimetable(String termLabel, List<MeetingBlock> meetings, List<String> conflicts) {
        this.termLabel = Objects.requireNonNull(termLabel, "termLabel");
        this.meetings = List.copyOf(Objects.requireNonNull(meetings, "meetings"));
        this.conflicts = List.copyOf(Objects.requireNonNull(conflicts, "conflicts"));
    }

    public String getTermLabel() {
        return termLabel;
    }

    public List<MeetingBlock> getMeetings() {
        return meetings;
    }

    public List<String> getConflicts() {
        return conflicts;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TermTimetable)) {
            return false;
        }
        TermTimetable that = (TermTimetable) o;
        return termLabel.equals(that.termLabel) && meetings.equals(that.meetings) && conflicts.equals(that.conflicts);
    }

    @Override
    public int hashCode() {
        return Objects.hash(termLabel, meetings, conflicts);
    }

    @Override
    public String toString() {
        return "TermTimetable{" + termLabel + ", meetings=" + meetings + ", conflicts=" + conflicts + "}";
    }
}

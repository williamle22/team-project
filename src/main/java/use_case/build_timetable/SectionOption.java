package use_case.build_timetable;

import java.util.List;
import java.util.Objects;

/**
 * One section the student can choose, such as {@code LEC0101}, with its weekly meetings. A section with no meetings is
 * asynchronous.
 */
public final class SectionOption {
    private final String code;
    private final List<MeetingBlock> meetings;
    private final List<String> instructors;

    /** Creates a section option. */
    public SectionOption(String code, List<MeetingBlock> meetings, List<String> instructors) {
        this.code = Objects.requireNonNull(code, "code");
        this.meetings = List.copyOf(Objects.requireNonNull(meetings, "meetings"));
        this.instructors = List.copyOf(Objects.requireNonNull(instructors, "instructors"));
    }

    public String getCode() {
        return code;
    }

    public List<MeetingBlock> getMeetings() {
        return meetings;
    }

    public List<String> getInstructors() {
        return instructors;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SectionOption)) {
            return false;
        }
        SectionOption that = (SectionOption) o;
        return code.equals(that.code) && meetings.equals(that.meetings) && instructors.equals(that.instructors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, meetings, instructors);
    }

    @Override
    public String toString() {
        return "SectionOption{" + code + ", meetings=" + meetings + ", instructors=" + instructors + "}";
    }
}

package use_case.view_course_details;

import java.util.List;
import java.util.Objects;

/**
 * One requirement as text: a readable version, the original calendar text, and any notes.
 */
public final class RequirementText {
    private final String readable;
    private final String calendarText;
    private final List<String> notes;

    public RequirementText(String readable, String calendarText, List<String> notes) {
        this.readable = Objects.requireNonNull(readable, "readable");
        this.calendarText = Objects.requireNonNull(calendarText, "calendarText");
        this.notes = List.copyOf(notes);
    }

    public static RequirementText none() {
        return new RequirementText("", "", List.of());
    }

    public String getCalendarText() {
        return calendarText;
    }

    public String getReadable() {
        return readable;
    }

    public List<String> getNotes() {
        return notes;
    }


    @Override
    public String toString() {
        return "Requirement {" + readable + ", " + calendarText + ", " + notes + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RequirementText that = (RequirementText) o;
        return java.util.Objects.equals(readable, that.readable)
                && java.util.Objects.equals(calendarText, that.calendarText)
                && java.util.Objects.equals(notes, that.notes);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(readable, calendarText, notes);
    }
}

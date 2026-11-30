package interface_adapter.view_course_details;

import lombok.Getter;

import java.util.Objects;

public final class ViewCourseDetailsRequirementBlock {
    private final String title;
    private final String readable;
    private final String calendarText;

    public ViewCourseDetailsRequirementBlock (String title, String readable, String calendarText){
        this.title = Objects.requireNonNull(title, "title");
        this.readable = Objects.requireNonNull(readable, "readable");
        this.calendarText = Objects.requireNonNull(calendarText, "calendarText");
    }

    public String getTitle(){
        return title;
    }

    public String getReadable(){
        return readable;
    }

    public String getCalendarText(){
        return calendarText;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ViewCourseDetailsRequirementBlock)) {
            return false;
        }
        ViewCourseDetailsRequirementBlock that = (ViewCourseDetailsRequirementBlock) o;
        return title.equals(that.title) && readable.equals(that.readable)
                && calendarText.equals(that.calendarText);
    }

    @Override
    public int hashCode(){
        return Objects.hash(title,readable,calendarText);
    }

    @Override
    public String toString(){
        return "RequirementBlock {"+title+ "," + readable +", "+calendarText+"}";
    }

}

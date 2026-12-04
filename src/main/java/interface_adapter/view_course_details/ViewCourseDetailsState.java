package interface_adapter.view_course_details;

import javax.swing.text.View;
import java.util.List;
import java.util.Objects;

/**
 * What the course details panel shows. If {@code error} isn't empty, the panel shows it instead of the details.
 * After a successful request, {@code requirements} always holds three blocks: prerequisites, corequisites, and
 * exclusions.
 */
public class ViewCourseDetailsState{
    private String heading= "";
    private String facts= "";
    private String description = "";
    private String sessions= "";
    private List<ViewCourseDetailsRequirementBlock> requirements = List.of();
    private String error = "";
    private String courseCode = "";

    public String getHeading(){
        return heading;
    }

    public void setHeading(String heading){
        this.heading = heading;
    }

    public String getFacts(){
        return facts;
    }

    public void setFacts(String facts){
        this.facts = facts;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public String getSessions(){
        return sessions;
    }

    public void setSessions(String sessions){
        this.sessions = sessions;
    }

    public List<ViewCourseDetailsRequirementBlock> getRequirements(){
        return requirements;
    }

    public void setRequirements(List<ViewCourseDetailsRequirementBlock> requirements){
        this.requirements = List.copyOf(requirements);
    }

    public String getError(){
        return error;
    }

    public void setError(String error){
        this.error= error;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    @Override
    public boolean equals(Object o){
        if (this ==o){
            return true;
        }
        if (!(o instanceof ViewCourseDetailsState)){
            return false;
        }
        ViewCourseDetailsState that = (ViewCourseDetailsState) o;
        return Objects.equals(heading, that.heading) && Objects.equals(facts, that.facts) &&
                Objects.equals(description, that.description) && Objects.equals(sessions,that.sessions)
                && Objects.equals(requirements,that.requirements) && Objects.equals(error,that.error)
                && Objects.equals(courseCode, that.courseCode);

    }

    @Override
    public int hashCode(){
        return Objects.hash(courseCode, heading, facts, sessions, description, requirements, error);
    }

    @Override
    public String toString(){
        return "ViewCourseDetailsState{" + heading + ", " + error + "}";
    }
}

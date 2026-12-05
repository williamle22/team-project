package interface_adapter.dgx;

import entity.term.AcademicTerm;
import entity.term.Season;
import use_case.add_course_to_plan.AddCourseToPlanInputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanInputData;
import use_case.add_program_to_plan.AddProgramToPlanInputBoundary;
import use_case.add_program_to_plan.AddProgramToPlanInputData;
import use_case.add_term_to_plan.AddTermToPlanInputBoundary;
import use_case.add_term_to_plan.AddTermToPlanInputData;
import use_case.remove_program_from_plan.RemoveProgramFromPlanInputBoundary;
import use_case.remove_program_from_plan.RemoveProgramFromPlanInputData;
import use_case.remove_term_from_plan.RemoveTermInputBoundary;
import use_case.remove_term_from_plan.RemoveTermInputData;
import use_case.remove_course_from_plan.RemoveCourseFromPlanInputBoundary;
import use_case.remove_course_from_plan.RemoveCourseFromPlanInputData;
import use_case.update_program_status.UpdateProgramStatusInputBoundary;
import use_case.update_program_status.UpdateProgramStatusInputData;

import java.util.Objects;
import java.util.UUID;

/** Planner-facing facade for actions that create or update a plan. */
public final class PlanController {
    private final AddCourseToPlanInputBoundary addCourse;
    private final AddTermToPlanInputBoundary addTerm;
    private final RemoveTermInputBoundary removeTerm;
    private final AddProgramToPlanInputBoundary addProgram;
    private final RemoveProgramFromPlanInputBoundary removeProgram;
    private final UpdateProgramStatusInputBoundary updateProgramStatus;
    private final RemoveCourseFromPlanInputBoundary removeCourse;

    public PlanController(AddCourseToPlanInputBoundary addCourse,
                          AddTermToPlanInputBoundary addTerm,
                          RemoveTermInputBoundary removeTerm,
                          AddProgramToPlanInputBoundary addProgram,
                          RemoveProgramFromPlanInputBoundary removeProgram,
                          UpdateProgramStatusInputBoundary updateProgramStatus,
                          RemoveCourseFromPlanInputBoundary removeCourse) {
        this.addCourse = Objects.requireNonNull(addCourse, "addCourse");
        this.addTerm = Objects.requireNonNull(addTerm, "addTerm");
        this.removeTerm = Objects.requireNonNull(removeTerm, "removeTerm");
        this.addProgram = Objects.requireNonNull(addProgram, "addProgram");
        this.removeProgram = Objects.requireNonNull(removeProgram, "removeProgram");
        this.updateProgramStatus = Objects.requireNonNull(updateProgramStatus, "updateProgramStatus");
        this.removeCourse = Objects.requireNonNull(removeCourse, "removeCourse");
    }

    public void addCourse(UUID planId, String courseCode, int year, String season) {
        addCourse.execute(new AddCourseToPlanInputData(planId, courseCode,
                new AcademicTerm(Season.valueOf(season), year)));
    }

    public void moveCourse(UUID planId, String courseCode, int sourceYear, String sourceSeason,
                           int targetYear, String targetSeason) {
        addCourse.execute(new AddCourseToPlanInputData(planId, courseCode,
                new AcademicTerm(Season.valueOf(targetSeason), targetYear),
                new AcademicTerm(Season.valueOf(sourceSeason), sourceYear)));
    }

    public void addTerm(UUID planId, String season, int year) {
        addTerm.execute(new AddTermToPlanInputData(planId, season, year));
    }

    public void removeTerm(UUID planId, String season, int year) {
        removeTerm.execute(new RemoveTermInputData(planId, season, year));
    }

    public void addProgram(UUID planId, String programCode) {
        addProgram.execute(new AddProgramToPlanInputData(planId, programCode));
    }

    public void removeProgram(UUID planId, String programCode) {
        removeProgram.execute(new RemoveProgramFromPlanInputData(planId, programCode));
    }

    public void updateProgramStatus(UUID planId, String programCode, String status) {
        updateProgramStatus.execute(new UpdateProgramStatusInputData(planId, programCode, status));
    }

    public void removeCourse(UUID planId, String courseCode, String sourceSeason, int sourceYear) {
        removeCourse.execute(new RemoveCourseFromPlanInputData(planId, courseCode, sourceSeason, sourceYear));
    }
}

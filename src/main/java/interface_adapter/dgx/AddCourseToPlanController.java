package interface_adapter.dgx;

import entity.term.AcademicTerm;
import entity.term.Season;
import use_case.add_course_to_plan.AddCourseToPlanInputBoundary;
import use_case.add_course_to_plan.AddCourseToPlanInputData;

import java.util.Objects;
import java.util.UUID;

/** Translates a dropped course and term target into an add-course request. */
public final class AddCourseToPlanController {
    private final AddCourseToPlanInputBoundary interactor;

    public AddCourseToPlanController(AddCourseToPlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void execute(UUID planId, String courseCode, int year, String season) {
        Season targetSeason = Season.valueOf(season);
        interactor.execute(new AddCourseToPlanInputData(planId, courseCode, new AcademicTerm(targetSeason, year)));
    }

    public void move(UUID planId, String courseCode, int sourceYear, String sourceSeason,
                     int targetYear, String targetSeason) {
        interactor.execute(new AddCourseToPlanInputData(planId, courseCode,
                new AcademicTerm(Season.valueOf(targetSeason), targetYear),
                new AcademicTerm(Season.valueOf(sourceSeason), sourceYear)));
    }
}

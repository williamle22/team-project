package use_case.view_course_evals;

import entity.course_eval.CourseEvals;
import entity.course_eval.EvalItem;
import entity.course_eval.SectionEval;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/** Use Case 4: loads a course's evaluations and copies them into output data. */
public final class ViewCourseEvalsInteractor implements ViewCourseEvalsInputBoundary {
    /** "I would recommend this course to other students." The one score each section row shows. */
    private static final String RECOMMEND = "ARTSC3";

    private final CourseEvalReader reader;
    private final ViewCourseEvalsOutputBoundary presenter;

    public ViewCourseEvalsInteractor(CourseEvalReader reader, ViewCourseEvalsOutputBoundary presenter) {
        this.reader = reader;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewCourseEvalsInputData input) {
        String code = input.getCourseCode();

        CourseEvals evals;
        try {
            evals = reader.findEvals(code);
        } catch (CourseEvalUnavailableException e) {
            presenter.prepareFailView("Course evaluations couldn't be loaded: " + e.getMessage());
            return;
        }

        if (evals.isEmpty()) {
            presenter.prepareNoDataView(code);
            return;
        }

        List<ItemResult> items = new ArrayList<>();
        for (EvalItem item : evals.getItems()) {
            OptionalDouble mean = evals.mean(item.getId());
            if (mean.isPresent()) {
                items.add(new ItemResult(item.getQuestion(), mean.getAsDouble()));
            }
        }

        List<SectionResult> sections = new ArrayList<>();
        for (SectionEval s : evals.getSections()) {
            sections.add(new SectionResult(s.getTerm().toString(), s.getSection(), s.getInstructor(),
                    s.getInvited(), s.getResponses(), s.score(RECOMMEND)));
        }

        presenter.prepareSuccessView(new ViewCourseEvalsOutputData(code, items, sections));
    }
}
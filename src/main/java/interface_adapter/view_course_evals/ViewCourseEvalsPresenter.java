package interface_adapter.view_course_evals;

import use_case.view_course_evals.ItemResult;
import use_case.view_course_evals.SectionResult;
import use_case.view_course_evals.ViewCourseEvalsOutputBoundary;
import use_case.view_course_evals.ViewCourseEvalsOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

/** Turns Use Case 4's results into the text the course evaluations panel shows. */
public final class ViewCourseEvalsPresenter implements ViewCourseEvalsOutputBoundary {
    private static final String HEADING_SUFFIX = " course evaluations";
    private static final String DEFAULT_HEADING = "Course evaluations";
    private static final String NO_SCORE = "-";

    private final ViewCourseEvalsViewModel viewModel;

    public ViewCourseEvalsPresenter(ViewCourseEvalsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewCourseEvalsOutputData data) {
        ViewCourseEvalsState state = new ViewCourseEvalsState();

        state.setHeading(data.getCourseCode() + HEADING_SUFFIX);
        state.setOverview(overview(data.getSections()));

        List<List<String>> items = new ArrayList<>();
        for (ItemResult item : data.getItems()) {
            items.add(List.of(item.getQuestion(), score(item.getMean())));
        }
        state.setItems(items);

        List<List<String>> sections = new ArrayList<>();
        for (SectionResult s : data.getSections()) {
            sections.add(List.of(s.getTerm(), s.getSection(), s.getInstructor(), responses(s),
                    recommend(s.getRecommend())));
        }
        state.setSections(sections);

        update(state);
    }

    @Override
    public void prepareNoDataView(String courseCode) {
        ViewCourseEvalsState state = new ViewCourseEvalsState();
        state.setHeading(courseCode + HEADING_SUFFIX);
        state.setMessage("No evaluations found for " + courseCode + ".");
        update(state);
    }

    @Override
    public void prepareFailView(String message) {
        ViewCourseEvalsState state = new ViewCourseEvalsState();
        state.setHeading(DEFAULT_HEADING);
        state.setMessage(message);
        update(state);
    }

    private void update(ViewCourseEvalsState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    private static String overview(List<SectionResult> sections) {
        if (sections.isEmpty()) {
            return "";
        }
        String newest = sections.get(0).getTerm();
        String oldest = sections.get(sections.size() - 1).getTerm();
        String count = sections.size() == 1 ? "1 evaluation" : sections.size() + " evaluations";
        return count + ", " + oldest + " to " + newest;
    }

    private static String score(double mean) {
        return String.format(Locale.ROOT, "%.1f / 5", mean);
    }

    private static String responses(SectionResult s) {
        if (s.getInvited() == 0) {
            return s.getResponses() + " responses";
        }
        return s.getResponses() + " of " + s.getInvited();
    }

    private static String recommend(OptionalDouble recommend) {
        return recommend.isPresent() ? score(recommend.getAsDouble()) : NO_SCORE;
    }
}
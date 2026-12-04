package interface_adapter.view_course_evals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_course_evals.ItemResult;
import use_case.view_course_evals.SectionResult;
import use_case.view_course_evals.ViewCourseEvalsOutputData;

import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewCourseEvalsPresenterTest {
    private ViewCourseEvalsViewModel viewModel;
    private ViewCourseEvalsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new ViewCourseEvalsViewModel();
        presenter = new ViewCourseEvalsPresenter(viewModel);
    }

    private static ViewCourseEvalsOutputData data(SectionResult... sections) {
        return new ViewCourseEvalsOutputData("CSC207H1", List.of(new ItemResult("Q1", 3.94)), List.of(sections));
    }

    private static SectionResult section(String term, int invited, int responses, OptionalDouble recommend) {
        return new SectionResult(term, "LEC0101", "Bahar Aameri", invited, responses, recommend);
    }

    @Test
    void showsHeadingAndItems() {
        presenter.prepareSuccessView(data(section("Fall 2025", 161, 49, OptionalDouble.of(4.1))));

        ViewCourseEvalsState state = viewModel.getState();
        assertEquals("CSC207H1 course evaluations", state.getHeading());
        assertEquals(List.of(List.of("Q1", "3.9 / 5")), state.getItems());
        assertEquals("", state.getMessage());
    }

    @Test
    void overviewGivesCountAndTermRange() {
        presenter.prepareSuccessView(data(section("Summer 2026", 10, 5, OptionalDouble.empty()),
                section("Fall 2019", 10, 5, OptionalDouble.empty())));

        assertEquals("2 evaluations, Fall 2019 to Summer 2026", viewModel.getState().getOverview());
    }

    @Test
    void overviewForOneEvaluation() {
        presenter.prepareSuccessView(data(section("Fall 2025", 10, 5, OptionalDouble.empty())));

        assertEquals("1 evaluation, Fall 2025 to Fall 2025", viewModel.getState().getOverview());
    }

    @Test
    void overviewEmptyWithoutSections() {
        presenter.prepareSuccessView(data());

        assertEquals("", viewModel.getState().getOverview());
    }

    @Test
    void sectionRowShowsResponsesOfInvitedAndRecommend() {
        presenter.prepareSuccessView(data(section("Fall 2025", 161, 49, OptionalDouble.of(4.1))));

        assertEquals(List.of(List.of("Fall 2025", "LEC0101", "Bahar Aameri", "49 of 161", "4.1 / 5")),
                viewModel.getState().getSections());
    }

    @Test
    void zeroInvitedShowsResponsesOnly() {
        presenter.prepareSuccessView(data(section("Fall 2025", 0, 20, OptionalDouble.of(4.1))));

        assertEquals("20 responses", viewModel.getState().getSections().get(0).get(3));
    }

    @Test
    void missingRecommendShowsDash() {
        presenter.prepareSuccessView(data(section("Fall 2025", 10, 5, OptionalDouble.empty())));

        assertEquals("-", viewModel.getState().getSections().get(0).get(4));
    }

    @Test
    void noDataSetsMessageAndClearsLists() {
        presenter.prepareSuccessView(data(section("Fall 2025", 10, 5, OptionalDouble.empty())));

        presenter.prepareNoDataView("CSC207H1");

        ViewCourseEvalsState state = viewModel.getState();
        assertEquals("CSC207H1 course evaluations", state.getHeading());
        assertEquals("No evaluations found for CSC207H1.", state.getMessage());
        assertEquals(List.of(), state.getItems());
        assertEquals(List.of(), state.getSections());
        assertEquals("", state.getOverview());
    }

    @Test
    void failSetsMessageAndClearsLists() {
        presenter.prepareSuccessView(data(section("Fall 2025", 10, 5, OptionalDouble.empty())));

        presenter.prepareFailView("Course evaluations couldn't be loaded: disk error");

        ViewCourseEvalsState state = viewModel.getState();
        assertEquals("Course evaluations", state.getHeading());
        assertEquals("Course evaluations couldn't be loaded: disk error", state.getMessage());
        assertEquals(List.of(), state.getItems());
        assertEquals(List.of(), state.getSections());
    }
}
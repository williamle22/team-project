package interface_adapter.view_course_details;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_course_details.RequirementText;
import use_case.view_course_details.ViewCourseDetailsOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewCourseDetailsPresenterTest {
    private static final String DOT = " \u00B7 ";

    private ViewCourseDetailsViewModel viewModel;
    private ViewCourseDetailsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new ViewCourseDetailsViewModel();
        presenter = new ViewCourseDetailsPresenter(viewModel);
    }

    private static ViewCourseDetailsOutputData data(List<String> breadth, List<String> fallWinter,
                                                    List<String> summer, RequirementText prereq) {
        return new ViewCourseDetailsOutputData("CSC207H1", "Software Design", "Design patterns.", 0.5,
                breadth, fallWinter, summer, prereq, RequirementText.none(), RequirementText.none());
    }

    private static ViewCourseDetailsOutputData basic() {
        return data(List.of("Thought, Belief and Behaviour (2)"), List.of("F"), List.of(),
                RequirementText.none());
    }

    @Test
    void showsHeadingFactsAndDescription() {
        presenter.prepareSuccessView(basic());

        ViewCourseDetailsState state = viewModel.getState();
        assertEquals("CSC207H1: Software Design", state.getHeading());
        assertEquals("0.5 credits" + DOT + "Breadth: Thought, Belief and Behaviour (2)", state.getFacts());
        assertEquals("Design patterns.", state.getDescription());
        assertEquals("", state.getError());
    }

    @Test
    void omitsBreadthWhenEmpty() {
        presenter.prepareSuccessView(data(List.of(), List.of("F"), List.of(), RequirementText.none()));

        assertEquals("0.5 credits", viewModel.getState().getFacts());
    }

    @Test
    void mapsFallWinterSessions() {
        presenter.prepareSuccessView(data(List.of(), List.of("F", "S", "Y"), List.of(), RequirementText.none()));

        assertEquals("Offered: Fall, Winter, Fall-Winter (full year)", viewModel.getState().getSessions());
    }

    @Test
    void mapsSummerSessions() {
        presenter.prepareSuccessView(data(List.of(), List.of(), List.of("F", "S", "Y"), RequirementText.none()));

        assertEquals("Offered: Summer F, Summer S, Summer Y", viewModel.getState().getSessions());
    }

    @Test
    void passesThroughUnknownSectionCode() {
        presenter.prepareSuccessView(data(List.of(), List.of("X"), List.of(), RequirementText.none()));

        assertEquals("Offered: X", viewModel.getState().getSessions());
    }

    @Test
    void notOfferedWhenNoSessions() {
        presenter.prepareSuccessView(data(List.of(), List.of(), List.of(), RequirementText.none()));

        assertEquals("Not offered this year", viewModel.getState().getSessions());
    }

    @Test
    void alwaysThreeRequirementBlocksInOrder() {
        presenter.prepareSuccessView(basic());

        List<ViewCourseDetailsRequirementBlock> blocks = viewModel.getState().getRequirements();
        assertEquals(3, blocks.size());
        assertEquals("Prerequisites", blocks.get(0).getTitle());
        assertEquals("Corequisites", blocks.get(1).getTitle());
        assertEquals("Exclusions", blocks.get(2).getTitle());
    }

    @Test
    void emptyRequirementShowsNone() {
        presenter.prepareSuccessView(basic());

        ViewCourseDetailsRequirementBlock prereq = viewModel.getState().getRequirements().get(0);
        assertEquals("None", prereq.getReadable());
        assertEquals("", prereq.getCalendarText());
    }

    @Test
    void appendsNotesToCalendarText() {
        RequirementText prereq = new RequirementText("CSC148H1", "CSC148H1", List.of("Note one", "Note two"));
        presenter.prepareSuccessView(data(List.of(), List.of("F"), List.of(), prereq));

        ViewCourseDetailsRequirementBlock block = viewModel.getState().getRequirements().get(0);
        assertEquals("CSC148H1", block.getReadable());
        assertEquals("CSC148H1\nNote one\nNote two", block.getCalendarText());
    }

    @Test
    void unparsedRequirementShowsCalendarTextOnly() {
        RequirementText prereq = new RequirementText("", "Some free text", List.of());
        presenter.prepareSuccessView(data(List.of(), List.of("F"), List.of(), prereq));

        ViewCourseDetailsRequirementBlock block = viewModel.getState().getRequirements().get(0);
        assertEquals("", block.getReadable());
        assertEquals("Some free text", block.getCalendarText());
    }

    @Test
    void failClearsOldDetails() {
        presenter.prepareSuccessView(basic());

        presenter.prepareFailView("XYZ123H1 isn't in the current calendar.");

        ViewCourseDetailsState state = viewModel.getState();
        assertEquals("XYZ123H1 isn't in the current calendar.", state.getError());
        assertEquals("", state.getHeading());
        assertEquals("", state.getDescription());
        assertEquals(List.of(), state.getRequirements());
    }
}
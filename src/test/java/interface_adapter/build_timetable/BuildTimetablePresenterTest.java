package interface_adapter.build_timetable;

import org.junit.jupiter.api.Test;
import use_case.build_timetable.ActivityChoice;
import use_case.build_timetable.BuildTimetableOutputData;
import use_case.build_timetable.CourseSections;
import use_case.build_timetable.MeetingBlock;
import use_case.build_timetable.SectionOption;
import use_case.build_timetable.TermTimetable;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildTimetablePresenterTest {
    private static final UUID PLAN = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID CSC148_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID MAT135_ID = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/494470";
    private static final String EMPTY = "No courses in this plan are in the current academic year.";

    private static final MeetingBlock LEC0101_MON = block("CSC148H1", "LEC0101", "LEC", DayOfWeek.MONDAY, 10, 0, 11,
            "MS 2172", MAP, true);
    private static final MeetingBlock LEC0101_WED = block("CSC148H1", "LEC0101", "LEC", DayOfWeek.WEDNESDAY, 9, 0,
            11, null, null, false);
    private static final MeetingBlock TUT0101_TUE = block("CSC148H1", "TUT0101", "TUT", DayOfWeek.TUESDAY, 10, 0, 11,
            "BA 1130", MAP, false);
    private static final MeetingBlock TUT0201_FRI = block("CSC148H1", "TUT0201", "TUT", DayOfWeek.FRIDAY, 10, 0, 11,
            null, null, false);
    private static final MeetingBlock MAT135_MON = block("MAT135H1", "LEC0101", "LEC", DayOfWeek.MONDAY, 10, 30, 11,
            null, null, true);

    private static final SectionOption LEC0101 =
            new SectionOption("LEC0101", List.of(LEC0101_MON, LEC0101_WED), List.of("Sadia Sharmin"));
    private static final SectionOption TUT0101 = new SectionOption("TUT0101", List.of(TUT0101_TUE), List.of());
    private static final SectionOption TUT0201 =
            new SectionOption("TUT0201", List.of(TUT0201_FRI), List.of("Adam Liu", "Staff"));

    private final TimetableViewModel viewModel = new TimetableViewModel();
    private final BuildTimetablePresenter presenter = new BuildTimetablePresenter(viewModel);

    private static MeetingBlock block(String code, String activity, String type, DayOfWeek day, int startHour,
                                      int startMinute, int endHour, String location, String mapUrl,
                                      boolean conflicting) {
        return new MeetingBlock(code, activity, type, day, LocalTime.of(startHour, startMinute),
                LocalTime.of(endHour, startMinute), location, mapUrl, conflicting);
    }

    private static CourseSections csc148(String chosenTutorial) {
        return new CourseSections(CSC148_ID, "CSC148H1", "Fall 2026", List.of(
                new ActivityChoice("LEC", List.of(LEC0101), "LEC0101"),
                new ActivityChoice("TUT", List.of(TUT0101, TUT0201), chosenTutorial)));
    }

    private static CourseSections mat135() {
        return new CourseSections(MAT135_ID, "MAT135H1", "Fall 2026", List.of(new ActivityChoice("LEC", List.of(
                new SectionOption("LEC0101", List.of(MAT135_MON), List.of()),
                new SectionOption("LEC5101", List.of(), List.of())), "LEC0101")));
    }

    private static BuildTimetableOutputData data(List<MeetingBlock> blocks, List<CourseSections> courses,
                                                 List<String> warnings) {
        List<TermTimetable> terms = blocks.isEmpty() && courses.isEmpty()
                ? List.of() : List.of(new TermTimetable("Fall 2026", blocks, List.of()));
        return new BuildTimetableOutputData(PLAN, terms, courses, warnings);
    }

    private TimetableState showTimetable() {
        presenter.prepareSuccessView(data(List.of(LEC0101_MON, LEC0101_WED, TUT0101_TUE, MAT135_MON),
                List.of(csc148("TUT0101"), mat135()), List.of("CSC148H1: choose a PRA.")));
        return viewModel.getState();
    }

    private SectionDropdown dropdown(String courseCode, String type) {
        return viewModel.getState().getDropdowns().stream()
                .filter(d -> d.getCourseCode().equals(courseCode) && d.getActivityType().equals(type))
                .findFirst().orElseThrow();
    }

    private String label(String courseCode, String type, String code) {
        return dropdown(courseCode, type).getItems().stream()
                .filter(i -> i.getCode().equals(Optional.ofNullable(code)))
                .findFirst().orElseThrow().getLabel();
    }

    @Test
    void conflictsShownAfterWarnings() {
        String clash = "CSC148H1 LEC0101 and MAT135H1 LEC0101 overlap on Monday at 10:30";
        String winterClash = "CSC148H1 TUT0101 and MAT135H1 TUT0101 overlap on Tuesday at 10:00";
        presenter.prepareSuccessView(new BuildTimetableOutputData(PLAN, List.of(
                new TermTimetable("Fall 2026", List.of(LEC0101_MON, MAT135_MON), List.of(clash)),
                new TermTimetable("Winter 2027", List.of(), List.of(winterClash))),
                List.of(csc148("TUT0101"), mat135()), List.of("CSC148H1: choose a PRA.")));

        assertEquals(List.of("CSC148H1: choose a PRA.", clash, winterClash), viewModel.getState().getWarnings());
        assertEquals("", viewModel.getState().getMessage());
    }

    @Test
    void blockPosition() {
        showTimetable();

        assertEquals(new GridBlock(1, 600, 660, "CSC148H1 TUT0101", "BA 1130", MAP, 0, false),
                viewModel.getState().getTerms().get(0).getBlocks().get(2));
    }

    @Test
    void noLocationIsEmptySubtitle() {
        showTimetable();

        assertEquals(new GridBlock(2, 540, 660, "CSC148H1 LEC0101", "", null, 0, false),
                viewModel.getState().getTerms().get(0).getBlocks().get(1));
    }

    @Test
    void successCopiesEveryPart() {
        TimetableState state = showTimetable();

        assertEquals(PLAN, state.getPlanId());
        assertFalse(state.isLoading());
        assertEquals("", state.getMessage());
        assertEquals("Fall 2026", state.getTerms().get(0).getLabel());
        assertTrue(state.getTerms().get(0).getBlocks().get(0).isConflicting());
        assertEquals(List.of("CSC148H1: choose a PRA."), state.getWarnings());
        assertEquals(3, state.getDropdowns().size());
        assertEquals(CSC148_ID, dropdown("CSC148H1", "TUT").getPlannedCourseId());
    }

    @Test
    void colourPerCourse() {
        List<GridBlock> blocks = showTimetable().getTerms().get(0).getBlocks();

        assertEquals(List.of(0, 0, 0, 1), List.of(blocks.get(0).getColour(), blocks.get(1).getColour(),
                blocks.get(2).getColour(), blocks.get(3).getColour()));
    }

    @Test
    void sameCodeTwiceKeepsFirstColour() {
        CourseSections retake = new CourseSections(UUID.randomUUID(), "CSC148H1", "Fall 2026", List.of());
        presenter.prepareSuccessView(data(List.of(MAT135_MON), List.of(csc148(null), retake, mat135()), List.of()));

        assertEquals(1, viewModel.getState().getTerms().get(0).getBlocks().get(0).getColour());
    }

    @Test
    void dropdownStartsWithChooseEntry() {
        showTimetable();

        assertEquals(new SectionItem(null, "Choose a TUT"), dropdown("CSC148H1", "TUT").getItems().get(0));
        assertEquals(List.of("TUT0101", "TUT0201"), List.of(
                dropdown("CSC148H1", "TUT").getItems().get(1).getCode().orElseThrow(),
                dropdown("CSC148H1", "TUT").getItems().get(2).getCode().orElseThrow()));
    }

    @Test
    void dropdownSelectsChosen() {
        showTimetable();

        assertEquals(1, dropdown("CSC148H1", "LEC").getSelected());
        assertEquals(1, dropdown("CSC148H1", "TUT").getSelected());

        presenter.prepareSuccessView(data(List.of(), List.of(csc148("TUT0201")), List.of()));
        assertEquals(2, dropdown("CSC148H1", "TUT").getSelected());
    }

    @Test
    void nothingChosenSelectsChooseEntry() {
        presenter.prepareSuccessView(data(List.of(), List.of(csc148(null)), List.of()));

        assertEquals(0, dropdown("CSC148H1", "TUT").getSelected());
    }

    @Test
    void staleChoiceSelectsChooseEntry() {
        presenter.prepareSuccessView(data(List.of(), List.of(csc148("TUT0301")), List.of()));

        assertEquals(0, dropdown("CSC148H1", "TUT").getSelected());
    }

    @Test
    void optionLabel() {
        showTimetable();

        assertEquals("LEC0101 · Mon 10:00–11:00, Wed 9:00–11:00", label("CSC148H1", "LEC", "LEC0101"));
        assertEquals("TUT0101 · Tue 10:00–11:00", label("CSC148H1", "TUT", "TUT0101"));
    }

    @Test
    void instructorsHidden() {
        showTimetable();

        assertEquals("TUT0201 · Fri 10:00–11:00", label("CSC148H1", "TUT", "TUT0201"));
    }

    @Test
    void fullYearMeetingListedOnce() {
        MeetingBlock thursday = block("ANT100Y1", "LEC0101", "LEC", DayOfWeek.THURSDAY, 15, 0, 17, null, null, false);
        presenter.prepareSuccessView(data(List.of(), List.of(new CourseSections(UUID.randomUUID(), "ANT100Y1",
                "Fall-Winter 2026-2027 (Y)", List.of(new ActivityChoice("LEC", List.of(
                        new SectionOption("LEC0101", List.of(thursday, thursday), List.of())), null)))), List.of()));

        assertEquals("LEC0101 · Thu 15:00–17:00", label("ANT100Y1", "LEC", "LEC0101"));
    }

    @Test
    void asynchronousLabel() {
        showTimetable();

        assertEquals("LEC5101 · asynchronous", label("MAT135H1", "LEC", "LEC5101"));
    }

    @Test
    void emptyStateMessage() {
        presenter.prepareSuccessView(data(List.of(), List.of(), List.of()));

        assertEquals(EMPTY, viewModel.getState().getMessage());
        assertFalse(viewModel.getState().isLoading());
    }

    @Test
    void warningsAloneAreNotEmptyState() {
        presenter.prepareSuccessView(data(List.of(), List.of(), List.of("Couldn't load sections for CSC148H1.")));

        assertEquals("", viewModel.getState().getMessage());
        assertEquals(List.of("Couldn't load sections for CSC148H1."), viewModel.getState().getWarnings());
    }

    @Test
    void coursesWithoutTermsAreNotEmptyState() {
        presenter.prepareSuccessView(new BuildTimetableOutputData(PLAN, List.of(), List.of(mat135()), List.of()));

        assertEquals("", viewModel.getState().getMessage());
    }

    @Test
    void termsWithoutCoursesAreNotEmptyState() {
        presenter.prepareSuccessView(new BuildTimetableOutputData(PLAN,
                List.of(new TermTimetable("Fall 2026", List.of(), List.of())), List.of(), List.of()));

        assertEquals("", viewModel.getState().getMessage());
    }

    @Test
    void loadingKeepsOldTimetable() {
        TimetableState before = showTimetable();

        presenter.prepareLoadingView();

        TimetableState after = viewModel.getState();
        assertTrue(after.isLoading());
        assertEquals("", after.getMessage());
        assertEquals(before.getTerms(), after.getTerms());
        assertEquals(before.getDropdowns(), after.getDropdowns());
        assertFalse(before.isLoading());
    }

    @Test
    void failClearsTimetable() {
        showTimetable();
        presenter.prepareLoadingView();

        presenter.prepareFailView("That plan no longer exists.");

        TimetableState state = viewModel.getState();
        assertEquals("That plan no longer exists.", state.getMessage());
        assertFalse(state.isLoading());
        assertEquals(List.of(), state.getTerms());
        assertEquals(List.of(), state.getDropdowns());
        assertEquals(List.of(), state.getWarnings());
        assertEquals(PLAN, state.getPlanId());
    }

    @Test
    void eachCallFiresTheNewState() {
        List<Object> fired = new ArrayList<>();
        viewModel.addPropertyChangeListener(e -> fired.add(e.getNewValue()));

        presenter.prepareLoadingView();
        presenter.prepareSuccessView(data(List.of(), List.of(), List.of()));
        presenter.prepareFailView("error");

        assertEquals(3, fired.size());
        assertSame(viewModel.getState(), fired.get(2));
    }
}

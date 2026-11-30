package use_case.build_timetable;

import data_access.plan.InMemoryPlanRepository;
import entity.catalog.Section;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.term.Placement;
import entity.timetable.Activity;
import entity.timetable.ActivityType;
import entity.timetable.CourseOffering;
import entity.timetable.Location;
import entity.timetable.MeetingTime;
import entity.timetable.TimetableChoice;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.CurrentAcademicYear;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static entity.term.AcademicTerm.fall;
import static entity.term.AcademicTerm.winter;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildTimetableInteractorTest {
    private static final Placement FALL_2025 = Placement.fallWinter(2025, Section.F);
    private static final Placement FALL_2026 = Placement.fallWinter(2026, Section.F);
    private static final Placement WINTER_2027 = Placement.fallWinter(2026, Section.S);
    private static final Placement FULL_YEAR_2026 = Placement.fallWinter(2026, Section.Y);
    private static final String MS_URL = "https://map.utoronto.ca/?id=1809#!m/494491";
    private static final Clock NOV_30_2026 =
            Clock.fixed(Instant.parse("2026-11-30T17:00:00Z"), ZoneId.of("America/Toronto"));

    private static final MeetingTime CSC148_MON = meeting(DayOfWeek.MONDAY, 10, 11, new Location("MS 2172", MS_URL));
    private static final MeetingTime CSC148_WED = meeting(DayOfWeek.WEDNESDAY, 9, 11, null);
    private static final MeetingTime CSC148_TUE = meeting(DayOfWeek.TUESDAY, 13, 14, new Location("BA 1130", null));
    private static final MeetingTime CSC148_THU = meeting(DayOfWeek.THURSDAY, 10, 11, null);
    private static final MeetingTime CSC148_FRI = meeting(DayOfWeek.FRIDAY, 10, 11, null);

    private static final CourseOffering CSC148 = new CourseOffering("CSC148H1", FALL_2026, List.of(
            new Activity("LEC0101", ActivityType.LEC, List.of(CSC148_MON, CSC148_WED), List.of("Sadia Sharmin")),
            new Activity("LEC0201", ActivityType.LEC, List.of(CSC148_TUE), List.of()),
            new Activity("TUT0101", ActivityType.TUT, List.of(CSC148_THU), List.of()),
            new Activity("TUT0201", ActivityType.TUT, List.of(CSC148_FRI), List.of("A. Liu"))));
    private static final CourseOffering MAT135 = new CourseOffering("MAT135H1", FALL_2026, List.of(
            new Activity("LEC0101", ActivityType.LEC,
                    List.of(new MeetingTime(fall(2026), DayOfWeek.MONDAY, LocalTime.of(10, 30),
                            LocalTime.of(11, 30), null)), List.of()),
            new Activity("LEC5101", ActivityType.LEC, List.of(), List.of())));
    private static final CourseOffering ANT100 = new CourseOffering("ANT100Y1", FULL_YEAR_2026, List.of(
            new Activity("LEC0101", ActivityType.LEC, List.of(
                    new MeetingTime(fall(2026), DayOfWeek.THURSDAY, LocalTime.of(15, 0), LocalTime.of(17, 0), null),
                    new MeetingTime(winter(2027), DayOfWeek.THURSDAY, LocalTime.of(15, 0), LocalTime.of(17, 0),
                            null)), List.of())));
    private static final CourseOffering CSC207_FALL = new CourseOffering("CSC207H1", FALL_2026, List.of(
            new Activity("LEC0101", ActivityType.LEC, List.of(), List.of())));

    private final InMemoryPlanRepository plans = new InMemoryPlanRepository();
    private final FakeTimetableSource source = new FakeTimetableSource();
    private final RecordingTimetablePresenter presenter = new RecordingTimetablePresenter();
    private final BuildTimetableInteractor interactor =
            new BuildTimetableInteractor(plans, source, new CurrentAcademicYear(NOV_30_2026), presenter);
    private final Plan plan = Plan.create("Plan");

    private static MeetingTime meeting(DayOfWeek day, int start, int end, Location location) {
        return new MeetingTime(fall(2026), day, LocalTime.of(start, 0), LocalTime.of(end, 0), location);
    }

    @BeforeEach
    void setUp() {
        plan.addTerm(fall(2025));
        plan.addTerm(winter(2026));
        plan.addTerm(fall(2026));
        plan.addTerm(winter(2027));
        source.offerings.put("CSC148H1", List.of(CSC148));
        source.offerings.put("MAT135H1", List.of(MAT135));
        source.offerings.put("ANT100Y1", List.of(ANT100));
        source.offerings.put("CSC207H1", List.of(CSC207_FALL));
    }

    private UUID add(String code, Placement placement, String... chosen) {
        PlannedCourse course = plan.addCourse(code, placement);
        if (chosen.length > 0) {
            TimetableChoice choice = TimetableChoice.empty();
            for (String activity : chosen) {
                choice = choice.with(ActivityType.fromString(activity.substring(0, 3)), activity);
            }
            plan.replaceCourse(course.withTimetable(choice));
        }
        return course.getId();
    }

    private BuildTimetableOutputData show() {
        plans.save(plan);
        interactor.execute(BuildTimetableInputData.show(plan.getId()));
        return presenter.data;
    }

    private BuildTimetableOutputData choose(UUID courseId, String type, String code) {
        plans.save(plan);
        interactor.execute(BuildTimetableInputData.choose(plan.getId(), courseId, type, code));
        return presenter.data;
    }

    private TimetableChoice savedChoice(UUID courseId) {
        return plans.findPlan(plan.getId()).orElseThrow().findCourse(courseId).orElseThrow().getTimetable()
                .orElseThrow();
    }

    private static List<MeetingBlock> grid(BuildTimetableOutputData data) {
        return data.getTerms().stream().flatMap(t -> t.getMeetings().stream()).collect(Collectors.toList());
    }

    private static MeetingBlock lec0101Monday(boolean conflicting) {
        return new MeetingBlock("CSC148H1", "LEC0101", "LEC", DayOfWeek.MONDAY, LocalTime.of(10, 0),
                LocalTime.of(11, 0), "MS 2172", MS_URL, conflicting);
    }

    private static MeetingBlock lec0101Wednesday() {
        return new MeetingBlock("CSC148H1", "LEC0101", "LEC", DayOfWeek.WEDNESDAY, LocalTime.of(9, 0),
                LocalTime.of(11, 0), null, null, false);
    }

    private static MeetingBlock csc148Block(String activity, String type, DayOfWeek day, int start,
                                            String location) {
        return new MeetingBlock("CSC148H1", activity, type, day, LocalTime.of(start, 0), LocalTime.of(start + 1, 0),
                location, null, false);
    }

    @Test
    void loadingShownFirst() {
        add("CSC148H1", FALL_2026);

        show();

        assertEquals(List.of("loading", "success"), presenter.calls);
    }

    @Test
    void missingPlanFails() {
        interactor.execute(BuildTimetableInputData.show(UUID.randomUUID()));

        assertEquals(List.of("loading", "fail"), presenter.calls);
        assertEquals("That plan no longer exists.", presenter.failMessage);
        assertTrue(source.requested.isEmpty());
    }

    @Test
    void noCurrentCoursesIsEmptySuccess() {
        add("CSC108H1", FALL_2025);

        BuildTimetableOutputData data = show();

        assertEquals(new BuildTimetableOutputData(plan.getId(), List.of(), List.of(), List.of()), data);
        assertTrue(source.requested.isEmpty());
    }

    @Test
    void otherYearsLeftOut() {
        add("CSC108H1", FALL_2025);
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");

        BuildTimetableOutputData data = show();

        assertEquals(List.of("CSC148H1"), source.requested);
        assertEquals(List.of("CSC148H1"),
                data.getCourses().stream().map(CourseSections::getCode).collect(Collectors.toList()));
        assertEquals(List.of(), data.getWarnings());
    }

    @Test
    void chosenSectionsOnGrid() {
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");

        BuildTimetableOutputData data = show();

        assertEquals(List.of(new TermTimetable("Fall 2026", List.of(lec0101Monday(false), lec0101Wednesday(),
                csc148Block("TUT0101", "TUT", DayOfWeek.THURSDAY, 10, null)), List.of())), data.getTerms());
    }

    @Test
    void fullYearCourseInBothTerms() {
        add("ANT100Y1", FULL_YEAR_2026, "LEC0101");

        BuildTimetableOutputData data = show();

        assertEquals(List.of("Fall 2026", "Winter 2027"),
                data.getTerms().stream().map(TermTimetable::getTermLabel).collect(Collectors.toList()));
        for (TermTimetable term : data.getTerms()) {
            assertEquals(List.of(new MeetingBlock("ANT100Y1", "LEC0101", "LEC", DayOfWeek.THURSDAY,
                    LocalTime.of(15, 0), LocalTime.of(17, 0), null, null, false)), term.getMeetings());
        }
    }

    @Test
    void conflictMarksBothBlocks() {
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");
        add("MAT135H1", FALL_2026, "LEC0101");

        List<MeetingBlock> blocks = grid(show());

        assertEquals(List.of(lec0101Monday(true), lec0101Wednesday(),
                csc148Block("TUT0101", "TUT", DayOfWeek.THURSDAY, 10, null),
                new MeetingBlock("MAT135H1", "LEC0101", "LEC", DayOfWeek.MONDAY, LocalTime.of(10, 30),
                        LocalTime.of(11, 30), null, null, true)), blocks);
    }

    @Test
    void conflictSentence() {
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");
        add("MAT135H1", FALL_2026, "LEC0101");

        assertEquals(List.of("CSC148H1 LEC0101 and MAT135H1 LEC0101 overlap on Monday at 10:30"),
                show().getTerms().get(0).getConflicts());
    }

    @Test
    void conflictSentenceUsesLaterStartWhicheverComesFirst() {
        add("MAT135H1", FALL_2026, "LEC0101");
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");

        assertEquals(List.of("MAT135H1 LEC0101 and CSC148H1 LEC0101 overlap on Monday at 10:30"),
                show().getTerms().get(0).getConflicts());
    }

    @Test
    void missingChoiceWarns() {
        add("CSC148H1", FALL_2026, "LEC0101");

        assertEquals(List.of("CSC148H1: choose a TUT."), show().getWarnings());
    }

    @Test
    void staleChoiceWarns() {
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0301");

        assertEquals(List.of("CSC148H1: TUT0301 is no longer offered."), show().getWarnings());
    }

    @Test
    void failedFetchWarnsAndShowsRest() {
        add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");
        add("MAT135H1", FALL_2026, "LEC0101");
        source.failing.add("MAT135H1");

        BuildTimetableOutputData data = show();

        assertEquals(List.of("Couldn't load sections for MAT135H1."), data.getWarnings());
        assertEquals(List.of("CSC148H1"),
                data.getCourses().stream().map(CourseSections::getCode).collect(Collectors.toList()));
        assertEquals(3, grid(data).size());
    }

    @Test
    void notOfferedInPlacementWarns() {
        add("CSC207H1", WINTER_2027);
        add("ABC123H1", FALL_2026);

        BuildTimetableOutputData data = show();

        assertEquals(List.of("CSC207H1 isn't offered in Winter 2027.", "ABC123H1 isn't offered in Fall 2026."),
                data.getWarnings());
        assertEquals(List.of(), data.getCourses());
        assertEquals(List.of(), data.getTerms());
    }

    @Test
    void requestsEachCodeOnce() {
        add("CSC148H1", FALL_2026);
        add("CSC148H1", WINTER_2027);

        show();

        assertEquals(List.of("CSC148H1"), source.requested);
    }

    @Test
    void optionsListEverySection() {
        UUID id = add("CSC148H1", FALL_2026, "LEC0101");

        BuildTimetableOutputData data = show();

        assertEquals(List.of(new CourseSections(id, "CSC148H1", "Fall 2026", List.of(
                new ActivityChoice("LEC", List.of(
                        new SectionOption("LEC0101", List.of(lec0101Monday(false), lec0101Wednesday()),
                                List.of("Sadia Sharmin")),
                        new SectionOption("LEC0201",
                                List.of(csc148Block("LEC0201", "LEC", DayOfWeek.TUESDAY, 13, "BA 1130")),
                                List.of())), "LEC0101"),
                new ActivityChoice("TUT", List.of(
                        new SectionOption("TUT0101",
                                List.of(csc148Block("TUT0101", "TUT", DayOfWeek.THURSDAY, 10, null)), List.of()),
                        new SectionOption("TUT0201",
                                List.of(csc148Block("TUT0201", "TUT", DayOfWeek.FRIDAY, 10, null)),
                                List.of("A. Liu"))), null)))), data.getCourses());
    }

    @Test
    void asynchronousSectionHasNoBlocks() {
        add("MAT135H1", FALL_2026, "LEC5101");

        BuildTimetableOutputData data = show();

        assertEquals(List.of(new TermTimetable("Fall 2026", List.of(), List.of())), data.getTerms());
        SectionOption async = data.getCourses().get(0).getActivities().get(0).getOptions().get(1);
        assertEquals(new SectionOption("LEC5101", List.of(), List.of()), async);
        assertEquals(List.of(), data.getWarnings());
    }

    @Test
    void choiceSavedAndShown() {
        UUID id = add("CSC148H1", FALL_2026);

        BuildTimetableOutputData data = choose(id, "TUT", "TUT0201");

        assertEquals(TimetableChoice.empty().with(ActivityType.TUT, "TUT0201"), savedChoice(id));
        assertEquals(List.of(csc148Block("TUT0201", "TUT", DayOfWeek.FRIDAY, 10, null)), grid(data));
        assertEquals("TUT0201", data.getCourses().get(0).getActivities().get(1).getChosen().orElseThrow());
        assertEquals(List.of("CSC148H1: choose a LEC."), data.getWarnings());
    }

    @Test
    void choiceReplacesOld() {
        UUID id = add("CSC148H1", FALL_2026, "TUT0101");

        BuildTimetableOutputData data = choose(id, "TUT", "TUT0201");

        assertEquals("TUT0201", savedChoice(id).get(ActivityType.TUT).orElseThrow());
        assertEquals(List.of(csc148Block("TUT0201", "TUT", DayOfWeek.FRIDAY, 10, null)), grid(data));
    }

    @Test
    void clearingChoiceWarnsAgain() {
        UUID id = add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");

        BuildTimetableOutputData data = choose(id, "TUT", null);

        assertTrue(savedChoice(id).get(ActivityType.TUT).isEmpty());
        assertEquals(List.of("CSC148H1: choose a TUT."), data.getWarnings());
        assertTrue(data.getCourses().get(0).getActivities().get(1).getChosen().isEmpty());
    }

    @Test
    void otherChoicesKept() {
        UUID id = add("CSC148H1", FALL_2026, "LEC0101", "TUT0101");

        choose(id, "TUT", "TUT0201");

        assertEquals("LEC0101", savedChoice(id).get(ActivityType.LEC).orElseThrow());
    }

    @Test
    void choiceForMissingCourseFails() {
        UUID id = add("CSC148H1", FALL_2026, "TUT0101");

        choose(UUID.randomUUID(), "TUT", "TUT0201");

        assertEquals(List.of("loading", "fail"), presenter.calls);
        assertEquals("That course is no longer in the plan.", presenter.failMessage);
        assertEquals("TUT0101", savedChoice(id).get(ActivityType.TUT).orElseThrow());
        assertTrue(source.requested.isEmpty());
    }

    @Test
    void showDoesNotChangeThePlan() {
        UUID id = add("CSC148H1", FALL_2026, "LEC0101");

        show();

        assertFalse(savedChoice(id).get(ActivityType.TUT).isPresent());
    }
}

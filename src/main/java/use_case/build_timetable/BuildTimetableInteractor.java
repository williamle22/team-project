package use_case.build_timetable;

import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.timetable.ActivityType;
import entity.timetable.Conflict;
import entity.timetable.CourseOffering;
import entity.timetable.Location;
import entity.timetable.MeetingTime;
import entity.timetable.ScheduledCourse;
import entity.timetable.ScheduledMeeting;
import entity.timetable.Timetable;
import entity.timetable.TimetableChoice;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import use_case.CurrentAcademicYear;
import use_case.PlanRepository;

/**
 * Use Case 11: builds a timetable for the plan's courses in the current academic year, with sections from a
 * {@link TimetableSource}. Warnings flag courses that couldn't load, courses that aren't offered in their placement,
 * and activities whose section is missing or no longer offered. Each term lists the meetings that overlap.
 */
public final class BuildTimetableInteractor implements BuildTimetableInputBoundary {
    private final PlanRepository plans;
    private final TimetableSource source;
    private final CurrentAcademicYear currentYear;
    private final BuildTimetableOutputBoundary presenter;

    /** Creates the Use Case 11 interactor. */
    public BuildTimetableInteractor(PlanRepository plans, TimetableSource source, CurrentAcademicYear currentYear,
            BuildTimetableOutputBoundary presenter) {
        this.plans = plans;
        this.source = source;
        this.currentYear = currentYear;
        this.presenter = presenter;
    }

    @Override
    public void execute(BuildTimetableInputData input) {
        presenter.prepareLoadingView();

        Optional<Plan> found = plans.findPlan(input.getPlanId());
        if (found.isEmpty()) {
            presenter.prepareFailView("That plan no longer exists.");
            return;
        }
        Plan plan = found.get();

        if (input.getPlannedCourseId().isPresent()) {
            Optional<PlannedCourse> course = plan.findCourse(input.getPlannedCourseId().get());
            if (course.isEmpty()) {
                presenter.prepareFailView("That course is no longer in the plan.");
                return;
            }

            ActivityType type = ActivityType.fromString(input.getActivityType().get());
            TimetableChoice choice = course.get().getTimetable().orElse(TimetableChoice.empty());
            TimetableChoice updated = input.getActivityCode().isPresent()
                    ? choice.with(type, input.getActivityCode().get())
                    : choice.without(type);

            plan.replaceCourse(course.get().withTimetable(updated));
            plans.save(plan);
        }

        List<PlannedCourse> current = plan.getCourses()
                                              .stream()
                                              .filter(c -> currentYear.isCurrent(c.getPlacement()))
                                              .collect(Collectors.toList());

        if (current.isEmpty()) {
            presenter.prepareSuccessView(new BuildTimetableOutputData(plan.getId(), List.of(), List.of(), List.of()));
            return;
        }

        TimetableFetch fetch =
                source.fetch(current.stream().map(PlannedCourse::getCode).distinct().collect(Collectors.toList()));

        List<String> warnings = new ArrayList<>();
        Map<UUID, ScheduledCourse> scheduled = new LinkedHashMap<>();

        for (PlannedCourse course : current) {
            String code = course.getCode();

            if (fetch.getFailedCodes().contains(code)) {
                warnings.add("Couldn't load sections for " + code + ".");
            } else {
                Optional<CourseOffering> co = fetch.offeringsFor(code)
                                                      .stream()
                                                      .filter(o -> o.getPlacement().equals(course.getPlacement()))
                                                      .findFirst();

                if (co.isEmpty()) {
                    warnings.add(code + " isn't offered in " + course.getPlacement() + ".");
                } else {
                    scheduled.put(course.getId(),
                            new ScheduledCourse(co.get(), course.getTimetable().orElse(TimetableChoice.empty())));
                }
            }
        }

        Timetable timetable = new Timetable(new ArrayList<>(scheduled.values()));
        warnings.addAll(choiceWarnings(timetable));
        List<CourseSections> courses =
                scheduled.entrySet().stream().map(e -> sections(e.getKey(), e.getValue())).collect(Collectors.toList());

        presenter.prepareSuccessView(new BuildTimetableOutputData(plan.getId(), terms(timetable), courses, warnings));
    }

    private List<TermTimetable> terms(Timetable timetable) {
        Set<ScheduledMeeting> conflicts = timetable.conflicts()
                                                  .stream()
                                                  .flatMap(c -> Stream.of(c.getFirst(), c.getSecond()))
                                                  .collect(Collectors.toSet());

        return timetable.termsCovered()
                .stream()
                .map(t
                        -> new TermTimetable(t.toString(),
                                timetable.meetingsIn(t)
                                        .stream()
                                        .map(m -> block(m, conflicts.contains(m)))
                                        .collect(Collectors.toList()),
                                timetable.conflicts()
                                        .stream()
                                        .filter(c -> c.getTerm().equals(t))
                                        .map(BuildTimetableInteractor::conflictSentence)
                                        .collect(Collectors.toList())))
                .collect(Collectors.toList());
    }

    private static MeetingBlock block(ScheduledMeeting meeting, boolean conflicting) {
        MeetingTime time = meeting.getTime();

        return new MeetingBlock(meeting.getCourseCode(), meeting.getActivityCode(), meeting.getType().getValue(),
                time.getDay(), time.getStart(), time.getEnd(), time.getLocation().map(Location::getName).orElse(null),
                time.getLocation().flatMap(Location::getMapUrl).orElse(null), conflicting);
    }

    private static String conflictSentence(Conflict conflict) {
        ScheduledMeeting f = conflict.getFirst();
        ScheduledMeeting s = conflict.getSecond();

        MeetingTime c = f.getTime().getStart().isAfter(s.getTime().getStart()) ? f.getTime() : s.getTime();

        return String.join(" ", f.getCourseCode(), f.getActivityCode(), "and", s.getCourseCode(), s.getActivityCode(),
                "overlap on", c.getDay().getDisplayName(TextStyle.FULL, Locale.ENGLISH), "at", c.getStart().toString());
    }

    private static List<String> choiceWarnings(Timetable timetable) {
        List<String> output = new ArrayList<>();

        for (Map.Entry<String, Set<ActivityType>> entry : timetable.missingChoices().entrySet()) {
            String code = entry.getKey();

            entry.getValue().forEach(at -> output.add(code + ": choose a " + at.getValue() + "."));
        }

        for (Map.Entry<String, Map<ActivityType, String>> entry : timetable.staleChoices().entrySet()) {
            String code = entry.getKey();

            entry.getValue().values().forEach(c -> output.add(code + ": " + c + " is no longer offered."));
        }

        return output;
    }

    private static CourseSections sections(UUID plannedCourseId, ScheduledCourse course) {
        CourseOffering co = course.getOffering();

        List<ActivityChoice> choices =
                co.activityTypes()
                        .stream()
                        .map(at
                                -> new ActivityChoice(at.getValue(),
                                        co.activitiesOf(at)
                                                .stream()
                                                .map(a
                                                        -> new SectionOption(a.getCode(),
                                                                a.getMeetings()
                                                                        .stream()
                                                                        .map(mt
                                                                                -> new ScheduledMeeting(
                                                                                        co.getCourseCode(), a.getCode(),
                                                                                        a.getType(), mt))
                                                                        .map(sm -> block(sm, false))
                                                                        .collect(Collectors.toList()),
                                                                a.getInstructors()))
                                                .collect(Collectors.toList()),
                                        course.getChoice().get(at).orElse(null)))
                        .collect(Collectors.toList());

        return new CourseSections(plannedCourseId, co.getCourseCode(), co.getPlacement().toString(), choices);
    }
}

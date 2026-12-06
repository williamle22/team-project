package interface_adapter.build_timetable;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import use_case.build_timetable.ActivityChoice;
import use_case.build_timetable.BuildTimetableOutputBoundary;
import use_case.build_timetable.BuildTimetableOutputData;
import use_case.build_timetable.CourseSections;
import use_case.build_timetable.MeetingBlock;
import use_case.build_timetable.SectionOption;

/**
 * Turns Use Case 11's results into week grids, section dropdowns, and warnings. Each course code gets its own colour,
 * and the overlap sentences come after the other warnings.
 */
public final class BuildTimetablePresenter implements BuildTimetableOutputBoundary {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("H:mm");
    private static final String DOT = " · ";
    private static final String DASH = "–";

    private final TimetableViewModel viewModel;

    /** Creates a presenter that updates {@code viewModel}. */
    public BuildTimetablePresenter(TimetableViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareLoadingView() {
        TimetableState state = new TimetableState(viewModel.getState());

        state.setLoading(true);
        state.setMessage("");

        show(state);
    }

    @Override
    public void prepareSuccessView(BuildTimetableOutputData data) {
        Map<String, Integer> colours = new HashMap<>();

        data.getCourses().forEach(c -> colours.putIfAbsent(c.getCode(), colours.size()));

        List<TermGrid> terms = data.getTerms()
                                       .stream()
                                       .map(t
                                               -> new TermGrid(t.getTermLabel(),
                                                       t.getMeetings()
                                                               .stream()
                                                               .map(b -> gridBlock(b, colours.get(b.getCourseCode())))
                                                               .collect(Collectors.toList())))
                                       .collect(Collectors.toList());
        List<SectionDropdown> dropdowns = new ArrayList<>();
        data.getCourses().forEach(c -> c.getActivities().forEach(a -> dropdowns.add(dropdown(c, a))));
        List<String> warnings = new ArrayList<>(data.getWarnings());
        data.getTerms().forEach(t -> warnings.addAll(t.getConflicts()));

        boolean empty = terms.isEmpty() && data.getCourses().isEmpty() && data.getWarnings().isEmpty();
        TimetableState state = new TimetableState(viewModel.getState());

        state.setPlanId(data.getPlanId());
        state.setLoading(false);
        state.setTerms(terms);
        state.setDropdowns(dropdowns);
        state.setWarnings(warnings);
        state.setMessage(empty ? "No courses in this plan are in the current academic year." : "");

        show(state);
    }

    @Override
    public void prepareFailView(String message) {
        TimetableState state = new TimetableState(viewModel.getState());

        state.setLoading(false);
        state.setMessage(message);
        state.setTerms(List.of());
        state.setDropdowns(List.of());
        state.setWarnings(List.of());

        show(state);
    }

    private void show(TimetableState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    private static GridBlock gridBlock(MeetingBlock block, int colour) {
        return new GridBlock(block.getDay().getValue() - 1, block.getStart().toSecondOfDay() / 60,
                block.getEnd().toSecondOfDay() / 60, block.getCourseCode() + " " + block.getActivityCode(),
                block.getLocation().orElse(""), block.getMapUrl().orElse(null), colour, block.isConflicting());
    }

    private static SectionDropdown dropdown(CourseSections course, ActivityChoice choice) {
        List<SectionItem> items =
                new ArrayList<>(List.of(new SectionItem(null, "Choose a " + choice.getActivityType())));

        choice.getOptions().forEach(so -> items.add(new SectionItem(so.getCode(), optionLabel(so))));

        int selected = 0;

        for (int i = 0; i < choice.getOptions().size(); i++) {
            if (choice.getOptions().get(i).getCode().equals(choice.getChosen().orElse(null))) {
                selected = i + 1;
            }
        }

        return new SectionDropdown(
                course.getPlannedCourseId(), course.getCode(), choice.getActivityType(), items, selected);
    }

    private static String optionLabel(SectionOption option) {
        List<String> parts = new ArrayList<>();

        parts.add(option.getCode());

        if (option.getMeetings().isEmpty()) {
            parts.add("asynchronous");
        } else {
            parts.add(option.getMeetings()
                            .stream()
                            .map(BuildTimetablePresenter::meetingLabel)
                            .distinct()
                            .collect(Collectors.joining(", ")));
        }

        return String.join(DOT, parts);
    }

    private static String meetingLabel(MeetingBlock block) {
        return block.getDay().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + TIME.format(block.getStart())
                + DASH + TIME.format(block.getEnd());
    }
}

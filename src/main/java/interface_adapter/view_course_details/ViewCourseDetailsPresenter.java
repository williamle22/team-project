package interface_adapter.view_course_details;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import use_case.view_course_details.RequirementText;
import use_case.view_course_details.ViewCourseDetailsOutputBoundary;
import use_case.view_course_details.ViewCourseDetailsOutputData;

/**
 * Turns UC3's results into the text that the user sees on the panel
 */
public class ViewCourseDetailsPresenter implements ViewCourseDetailsOutputBoundary {
    private static final String SEPARATOR = " \u00B7 ";
    private static final String NONE = "None";
    private static final String NOT_OFFERED = "Not offered this year";

    private final ViewCourseDetailsViewModel viewModel;

    public ViewCourseDetailsPresenter(ViewCourseDetailsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewCourseDetailsOutputData data) {
        ViewCourseDetailsState state = new ViewCourseDetailsState();

        state.setHeading(data.getCode() + ": " + data.getTitle());
        state.setFacts(facts(data));
        state.setDescription(data.getDescription());
        state.setSessions(sessions(data));
        state.setRequirements(List.of(
                block("Prerequisites", data.getPrerequisites()),
                block("Corequisites", data.getCorequisites()),
                block("Exclusions", data.getExclusions())));
        state.setCourseCode(data.getCode());
        update(state);
    }

    @Override
    public void prepareFailView(String message) {
        ViewCourseDetailsState state = new ViewCourseDetailsState();
        state.setError(message);
        update(state);
    }

    private void update(ViewCourseDetailsState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    private static String facts(ViewCourseDetailsOutputData data) {
        List<String> parts = new ArrayList<>();
        parts.add(String.format(Locale.ROOT, "%.1f credits", data.getWeight()));
        if (!data.getBreadth().isEmpty()) {
            parts.add("Breadth: " + String.join(", ", data.getBreadth()));
        }
        return String.join(SEPARATOR, parts);
    }

    private static String sessions(ViewCourseDetailsOutputData data) {
        List<String> offered = new ArrayList<>();
        for (String section : data.getFallWinterSections()) {
            offered.add(fallWinterName(section));
        }
        for (String section : data.getSummerSections()) {
            offered.add("Summer " + section);
        }
        return offered.isEmpty() ? NOT_OFFERED : "Offered: " + String.join(", ", offered);
    }

    private static String fallWinterName(String section) {
        switch (section) {
            case "F":
                return "Fall";
            case "S":
                return "Winter";
            case "Y":
                return "Fall-Winter (full year)";
            default:
                return section;
        }
    }

    private static ViewCourseDetailsRequirementBlock block(String title, RequirementText text) {
        String readable = text.getReadable();
        List<String> calendarLines = new ArrayList<>();
        if (!text.getCalendarText().isEmpty()) {
            calendarLines.add(text.getCalendarText());
        }
        calendarLines.addAll(text.getNotes());

        if (readable.isEmpty() && text.getCalendarText().isEmpty()) {
            readable = NONE;
        }
        return new ViewCourseDetailsRequirementBlock(title, readable,
                calendarLines.stream().collect(Collectors.joining("\n")));
    }
}

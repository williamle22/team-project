package interface_adapter.check_eligibility;

import entity.evaluation.Status;
import entity.term.AcademicTerm;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import use_case.check_eligibility.CheckEligibilityOutputBoundary;
import use_case.check_eligibility.CheckEligibilityOutputData;
import use_case.check_eligibility.CourseEligibility;
import use_case.check_eligibility.EligibilityLine;
import use_case.check_eligibility.PlanWarning;

/**
 * Turns Use Case 8's results into view lines and a one-line summary for each course. The summary names the deepest line
 * that decides the course's status, such as "Missing CSC148H1".
 */
public final class CheckEligibilityPresenter implements CheckEligibilityOutputBoundary {
    private static final Pattern COURSE_CODE = Pattern.compile("[A-Z]{3}\\d{3}[HY]\\d");

    private final EligibilityViewModel viewModel;

    /** Creates a presenter that updates {@code viewModel}. */
    public CheckEligibilityPresenter(EligibilityViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CheckEligibilityOutputData data) {
        Map<UUID, CourseEligibilityView> courses = new LinkedHashMap<>();

        for (CourseEligibility c : data.getCourses().values()) {
            courses.put(c.getPlannedCourseId(), toView(c));
        }

        EligibilityState state = new EligibilityState();
        state.setPlanId(data.getPlanId());
        state.setCourses(courses);
        List<String> planWarnings = new ArrayList<>();
        Map<String, List<String>> termWarnings = new LinkedHashMap<>();

        for (PlanWarning w : data.getPlanWarnings()) {
            if (w.getTerms().isEmpty()) {
                planWarnings.add(w.getText());
            }

            for (AcademicTerm term : w.getTerms()) {
                termWarnings.computeIfAbsent(term.toString(), t -> new ArrayList<>()).add(w.getText());
            }
        }

        state.setPlanWarnings(planWarnings);
        state.setTermWarnings(termWarnings);

        update(state);
    }

    @Override
    public void prepareFailView(String message) {
        EligibilityState state = new EligibilityState();
        state.setError(message);

        update(state);
    }

    private void update(EligibilityState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    private static CourseEligibilityView toView(CourseEligibility c) {
        List<EligibilityLineView> lines = toViews(c.getSections());
        String summary = summary(c.getOverall(), lines);

        return new CourseEligibilityView(c.getPlannedCourseId(), c.getCode(), status(c.getOverall()), summary, lines,
                c.getWarnings(), headline(c.getSections(), summary), requirements(c.getSections()));
    }

    private static String headline(List<EligibilityLine> sections, String summary) {
        long notMet = sections.stream().filter(s -> s.getStatus() == Status.NOT_MET).count();
        long review = sections.stream().filter(s -> s.getStatus() == Status.REVIEW).count();

        if (notMet > 0) {
            return notMet + " of " + sections.size() + " requirements not met";
        }
        if (review > 0) {
            return review + " of " + sections.size() + " requirements need review";
        }
        return summary;
    }

    private static List<String> requirements(List<EligibilityLine> sections) {
        return sections.stream()
                .filter(s -> s.getStatus() != Status.MET)
                .map(s -> s.getCalendarText().isEmpty() ? s.getText() : s.getCalendarText())
                .collect(Collectors.toList());
    }

    private static List<EligibilityLineView> toViews(List<EligibilityLine> lines) {
        return lines.stream()
                .map(l
                        -> new EligibilityLineView(
                                l.getText(), status(l.getStatus()), reason(l), toViews(l.getChildren())))
                .collect(Collectors.toList());
    }

    private static String reason(EligibilityLine line) {
        String reason = line.getReason().orElse("");
        return reason.equalsIgnoreCase(line.getText()) ? "" : reason;
    }

    private static String status(Status s) {
        return s.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String summary(Status overall, List<EligibilityLineView> lines) {
        if (overall == Status.MET) {
            return "Requirements met";
        }

        EligibilityLineView line = first(lines, status(overall));

        if (line == null) {
            return overall == Status.NOT_MET ? "Requirements not met" : "Needs review";
        }

        String detail = line.getReason().isEmpty() ? line.getText() : line.getReason();

        if (overall == Status.REVIEW) {
            return "Needs review: " + decapitalize(detail);
        }

        Matcher code = COURSE_CODE.matcher(line.getText());

        if (code.lookingAt() && line.getReason().startsWith(code.group())) {
            return "Missing " + line.getText();
        }

        return capitalize(detail);
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) {
            return s;
        }

        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String decapitalize(String s) {
        if (s.length() < 2 || !Character.isLowerCase(s.charAt(1))) {
            return s;
        }

        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    private static EligibilityLineView first(List<EligibilityLineView> lines, String status) {
        for (EligibilityLineView line : lines) {
            if (line.getStatus().equals(status)) {
                EligibilityLineView deeper = first(line.getChildren(), status);
                return deeper == null ? line : deeper;
            }
        }

        return null;
    }
}

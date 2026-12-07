package interface_adapter.check_graduation;

import entity.evaluation.Status;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import use_case.check_graduation.CheckGraduationOutputBoundary;
import use_case.check_graduation.CheckGraduationOutputData;
import use_case.check_graduation.ProgramSummary;
import use_case.check_graduation.RowLine;

/**
 * Turns Use Case 10's results into view lines and a one-line summary. It drops a reason that repeats its line's text,
 * and explains that a CGPA requirement stays unknown until the student enters final grades. It splits the courses that
 * a line counts into completed and planned courses, and adds each course's term.
 */
public final class CheckGraduationPresenter implements CheckGraduationOutputBoundary {
    private static final String CGPA_UNKNOWN = "CGPA unknown";

    private final GraduationViewModel viewModel;

    /** Creates a presenter that updates {@code viewModel}. */
    public CheckGraduationPresenter(GraduationViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(CheckGraduationOutputData data) {
        GraduationState state = new GraduationState();
        state.setPlanId(data.getPlanId());
        state.setProjected(data.isProjected());
        state.setStatus(status(data.getOverall()));
        state.setSummary(summary(data.getOverall(), data.isProjected()));
        List<String> completed = data.getCompleted();
        Map<String, String> placements = data.getPlacements();
        state.setDegree(lineView(data.getDegree(), completed, placements));
        state.setCombination(lineView(data.getCombination(), completed, placements));
        state.setWarnings(data.getWarnings());
        state.setDegreeNotes(data.getDegreeNotes());
        state.setPrograms(
                data.getPrograms()
                    .stream()
                    .map(p -> programView(p, completed, placements))
                    .collect(Collectors.toList()));

        update(state);
    }

    @Override
    public void prepareFailView(String message) {
        GraduationState state = new GraduationState();
        state.setError(message);

        update(state);
    }

    private void update(GraduationState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    private static ProgramView programView(ProgramSummary p, List<String> completed,
            Map<String, String> placements) {
        return new ProgramView(p.getCode(), p.getTitle(), status(p.getCompletion().getStatus()),
                lineView(p.getEnrolment(), completed, placements), lineView(p.getCompletion(), completed, placements),
                p.getNotes());
    }

    private static GraduationLineView lineView(RowLine line, List<String> completed, Map<String, String> placements) {
        String metBy = line.getClaimed()
                           .stream()
                           .filter(completed::contains)
                           .map(c -> placed(c, placements))
                           .collect(Collectors.joining(", "));
        String wouldBeMetBy = line.getClaimed()
                                  .stream()
                                  .filter(c -> !completed.contains(c))
                                  .map(c -> placed(c, placements))
                                  .collect(Collectors.joining(", "));
        return new GraduationLineView(line.getLabel(), line.getText(), status(line.getStatus()), reason(line), metBy,
                wouldBeMetBy, line.getChildren()
                                  .stream()
                                  .map(c -> lineView(c, completed, placements))
                                  .collect(Collectors.toList()));
    }

    private static String placed(String code, Map<String, String> placements) {
        return placements.containsKey(code) ? code + " (" + placements.get(code) + ")" : code;
    }

    private static String reason(RowLine line) {
        String reason = line.getReason().filter(r -> !r.equalsIgnoreCase(line.getText())).orElse("");

        if (reason.endsWith(CGPA_UNKNOWN)) {
            return reason + " until you enter final grades";
        }

        return reason;
    }

    private static String status(Status s) {
        return s.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    private static String summary(Status overall, boolean projected) {
        if (overall == Status.REVIEW) {
            return "Some requirements need review";
        }

        if (overall == Status.NOT_MET) {
            return projected ? "This plan doesn't meet every requirement" : "Not ready to graduate yet";
        }

        return projected ? "This plan meets every requirement" : "Ready to graduate";
    }
}

package interface_adapter.record_grades;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.stream.Collectors;
import use_case.record_grades.CourseGradeData;
import use_case.record_grades.GradesOutputData;
import use_case.record_grades.RecordGradesOutputBoundary;

public class RecordGradesPresenter implements RecordGradesOutputBoundary {
    private final GradesViewModel viewModel;

    public RecordGradesPresenter(GradesViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    @Override
    public void prepareSuccessView(GradesOutputData data) {
        List<GradeRow> rows = data.getCourses().stream()
                .map(this::toRow)
                .collect(Collectors.toList());

        GradesState state = new GradesState();
        state.setPlanId(data.getPlanId());
        state.setRows(rows);
        state.setSummary(formatSummary(data.getCgpa(), data.getCreditsCompleted()));
        state.setError("");

        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String message) {
        GradesState current = viewModel.getState();
        GradesState next = current == null ? new GradesState() : current.copy();
        next.setError(message);

        viewModel.setState(next);
        viewModel.firePropertyChanged();
    }

    private GradeRow toRow(CourseGradeData course) {
        String gradeText = course.getGrade()
                .map(String::valueOf)
                .orElse("");
        return new GradeRow(
                course.getId(),
                course.getCode(),
                course.getTerm(),
                gradeText,
                course.getLetter(),
                course.isCrNcr()
        );
    }

    private String formatSummary(OptionalDouble cgpa, double creditsCompleted) {
        String cgpaPart = cgpa.isPresent()
                ? "CGPA " + String.format(Locale.ROOT, "%.2f", cgpa.getAsDouble())
                : "CGPA -";
        String creditsPart = String.format(Locale.ROOT, "%.1f credits completed", creditsCompleted);
        return cgpaPart + " · " + creditsPart;
    }
}

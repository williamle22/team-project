package view.dgx;

import interface_adapter.check_graduation.GraduationLineView;
import interface_adapter.check_graduation.GraduationState;
import interface_adapter.check_graduation.GraduationViewModel;
import interface_adapter.check_graduation.ProgramView;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Objects;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import view.eligibility.WarningList;

/** Compact progress bar for a degree or program, backed by the latest graduation evaluation. */
final class GraduationProgressBar extends JProgressBar implements PropertyChangeListener {
    private final String programCode;

    static GraduationProgressBar forDegree(GraduationViewModel viewModel) {
        return new GraduationProgressBar(viewModel, null);
    }

    static GraduationProgressBar forProgram(GraduationViewModel viewModel, String programCode) {
        return new GraduationProgressBar(viewModel, Objects.requireNonNull(programCode, "programCode"));
    }

    private GraduationProgressBar(GraduationViewModel viewModel, String programCode) {
        super(0, 100);
        this.programCode = programCode;
        setStringPainted(true);
        setPreferredSize(new Dimension(105, 18));
        setMinimumSize(new Dimension(75, 18));
        viewModel.addPropertyChangeListener(this);
        render(viewModel.getState());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> propertyChange(event));
            return;
        }

        render((GraduationState) event.getNewValue());
    }

    private void render(GraduationState state) {
        GraduationLineView first;
        GraduationLineView second;
        String title;
        if (programCode == null) {
            if (state.getDegree() == null) {
                unavailable("Degree progress will appear after graduation is evaluated.");
                return;
            }
            first = state.getDegree();
            second = state.getCombination();
            title = "Degree";
        } else {
            ProgramView program = state.getPrograms()
                                          .stream()
                                          .filter(candidate -> candidate.getCode().equals(programCode))
                                          .findFirst()
                                          .orElse(null);
            if (program == null) {
                unavailable("Program progress will appear after graduation is evaluated.");
                return;
            }
            first = program.getEnrolment();
            second = program.getCompletion();
            title = "Graduation progress for " + program.getTitle();
        }

        int[] counts = new int[2];
        collect(first, counts);
        collect(second, counts);
        if (counts[1] == 0) {
            unavailable("No evaluated requirement rows.");
            return;
        }
        int percent = (int) Math.round(100.0 * counts[0] / counts[1]);
        setValue(percent);
        setString(percent + "%");
        setToolTipText(WarningList.tooltip("", List.of(title + ": " + counts[0] + " of " + counts[1]
                + " evaluated requirement rows met; review rows count as incomplete."), List.of()));
        getAccessibleContext().setAccessibleName(title + " " + percent + "%");
    }

    private void unavailable(String reason) {
        setValue(0);
        setString("—");
        setToolTipText(reason);
    }

    private static void collect(GraduationLineView line, int[] counts) {
        if (line.getChildren().isEmpty()) {
            counts[1]++;
            if ("met".equals(line.getStatus())) {
                counts[0]++;
            }
        } else {
            for (GraduationLineView child : line.getChildren()) {
                collect(child, counts);
            }
        }
    }
}

package interface_adapter.record_grades;

import java.util.Objects;
import java.util.UUID;
import use_case.record_grades.RecordGradesInputBoundary;

public class RecordGradesController {
    private final RecordGradesInputBoundary interactor;

    public RecordGradesController(RecordGradesInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void show(UUID planId) {
        interactor.show(planId);
    }

    public void recordGrade(UUID planId, UUID courseId, String grade) {
        interactor.recordGrade(planId, courseId, grade);
    }

    public void setCrNcr(UUID planId, UUID courseId, boolean crNcr) {
        interactor.setCrNcr(planId, courseId, crNcr);
    }
}

package interface_adapter.record_grades;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.record_grades.RecordGradesInputBoundary;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RecordGradesControllerTest {

    private static final class RecordingInteractor implements RecordGradesInputBoundary {
        private final List<String> calls = new ArrayList<>();
        private UUID lastPlanId;
        private UUID lastCourseId;
        private String lastGrade;
        private Boolean lastCrNcr;

        @Override
        public void show(UUID planId) {
            calls.add("show");
            this.lastPlanId = planId;
        }

        @Override
        public void recordGrade(UUID planId, UUID courseId, String grade) {
            calls.add("recordGrade");
            this.lastPlanId = planId;
            this.lastCourseId = courseId;
            this.lastGrade = grade;
        }

        @Override
        public void setCrNcr(UUID planId, UUID courseId, boolean crNcr) {
            calls.add("setCrNcr");
            this.lastPlanId = planId;
            this.lastCourseId = courseId;
            this.lastCrNcr = crNcr;
        }
    }

    private RecordingInteractor interactor;
    private RecordGradesController controller;
    private UUID planId;
    private UUID courseId;

    @BeforeEach
    void setUp() {
        interactor = new RecordingInteractor();
        controller = new RecordGradesController(interactor);
        planId = UUID.randomUUID();
        courseId = UUID.randomUUID();
    }

    @Test
    void showForwardsPlanIdUnchanged() {
        controller.show(planId);

        assertEquals(List.of("show"), interactor.calls);
        assertEquals(planId, interactor.lastPlanId);
    }

    @Test
    void recordGradeForwardsArgumentsUnchanged() {
        controller.recordGrade(planId, courseId, "  85 ");

        assertEquals(List.of("recordGrade"), interactor.calls);
        assertEquals(planId, interactor.lastPlanId);
        assertEquals(courseId, interactor.lastCourseId);
        assertEquals("  85 ", interactor.lastGrade);
    }

    @Test
    void setCrNcrForwardsArgumentsUnchanged() {
        controller.setCrNcr(planId, courseId, true);

        assertEquals(List.of("setCrNcr"), interactor.calls);
        assertEquals(planId, interactor.lastPlanId);
        assertEquals(courseId, interactor.lastCourseId);
        assertEquals(Boolean.TRUE, interactor.lastCrNcr);
    }
}

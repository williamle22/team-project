package use_case.record_grades;

import java.util.UUID;

public interface RecordGradesInputBoundary {
    void show(UUID planId);
    void recordGrade(UUID planId, UUID courseId, String grade);
    void setCrNcr(UUID planId, UUID courseId, boolean crNcr);
}
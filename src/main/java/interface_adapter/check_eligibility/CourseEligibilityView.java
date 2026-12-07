package interface_adapter.check_eligibility;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * One course's eligibility, formatted for display. {@code status} is {@code "met"}, {@code "not met"}, or {@code
 * "review"}.
 */
public final class CourseEligibilityView {
    private final UUID plannedCourseId;
    private final String code;
    private final String status;
    private final String summary;
    private final List<EligibilityLineView> lines;
    private final List<String> warnings;
    private final String headline;
    private final List<String> requirements;

    /** Creates a course's eligibility view with {@code summary} as its headline, and no requirements. */
    public CourseEligibilityView(UUID plannedCourseId, String code, String status, String summary,
            List<EligibilityLineView> lines, List<String> warnings) {
        this(plannedCourseId, code, status, summary, lines, warnings, summary, List.of());
    }

    /**
     * Creates a course's eligibility view. {@code headline} summarizes the requirements that aren't met, and
     * {@code requirements} gives the calendar text of each one.
     */
    public CourseEligibilityView(UUID plannedCourseId, String code, String status, String summary,
            List<EligibilityLineView> lines, List<String> warnings, String headline, List<String> requirements) {
        this.plannedCourseId = Objects.requireNonNull(plannedCourseId, "plannedCourseId");
        this.code = Objects.requireNonNull(code, "code");
        this.status = Objects.requireNonNull(status, "status");
        this.summary = Objects.requireNonNull(summary, "summary");
        this.lines = List.copyOf(Objects.requireNonNull(lines, "lines"));
        this.warnings = List.copyOf(Objects.requireNonNull(warnings, "warnings"));
        this.headline = Objects.requireNonNull(headline, "headline");
        this.requirements = List.copyOf(Objects.requireNonNull(requirements, "requirements"));
    }

    public UUID getPlannedCourseId() {
        return plannedCourseId;
    }

    public String getCode() {
        return code;
    }

    public String getStatus() {
        return status;
    }

    public String getSummary() {
        return summary;
    }

    public List<EligibilityLineView> getLines() {
        return lines;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public String getHeadline() {
        return headline;
    }

    public List<String> getRequirements() {
        return requirements;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CourseEligibilityView)) {
            return false;
        }
        CourseEligibilityView that = (CourseEligibilityView) o;
        return plannedCourseId.equals(that.plannedCourseId) && code.equals(that.code) && status.equals(that.status)
                && summary.equals(that.summary) && lines.equals(that.lines) && warnings.equals(that.warnings)
                && headline.equals(that.headline) && requirements.equals(that.requirements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plannedCourseId, code, status, summary, lines, warnings, headline, requirements);
    }

    @Override
    public String toString() {
        return "CourseEligibilityView{" + code + ", " + status + ", \"" + summary + "\", id=" + plannedCourseId
                + ", lines=" + lines + ", warnings=" + warnings + ", headline=" + headline + ", requirements="
                + requirements + "}";
    }
}

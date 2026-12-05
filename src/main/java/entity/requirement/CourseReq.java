package entity.requirement;

import java.util.Objects;
import java.util.Optional;

/**
 * A {@code course} node: met when the student has passed {@code code}, with at least {@code minGrade} percent if set.
 */
public final class CourseReq extends Requirement {
    private final String code;
    private final Integer minGrade;

    /**
     * Creates a {@code course} node. {@code minGrade} is a percent, or {@code null} when any passing grade counts.
     *
     * @throws IllegalArgumentException if {@code code} is blank or {@code minGrade} is outside 0-100
     */
    public CourseReq(String code, Integer minGrade, boolean concurrent) {
        super(concurrent);
        this.code = Objects.requireNonNull(code, "code");
        if (code.isBlank()) {
            throw new IllegalArgumentException("code is blank");
        }
        if (minGrade != null && (minGrade < 0 || minGrade > 100)) {
            throw new IllegalArgumentException("minGrade must be 0-100, was " + minGrade);
        }
        this.minGrade = minGrade;
    }

    public String getCode() {
        return code;
    }

    public Optional<Integer> getMinGrade() {
        return Optional.ofNullable(minGrade);
    }

    @Override
    public <R> R accept(RequirementVisitor<R> visitor) {
        return visitor.visitCourse(this);
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        CourseReq that = (CourseReq) o;
        return code.equals(that.code) && Objects.equals(minGrade, that.minGrade);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), code, minGrade);
    }

    @Override
    public String toString() {
        return "CourseReq{" + code + (minGrade == null ? "" : ", min " + minGrade)
                + (isConcurrent() ? ", concurrent" : "") + "}";
    }
}

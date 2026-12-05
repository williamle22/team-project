package use_case.view_course_evals;

import java.util.Objects;

/** The weighted average for one evaluation question. */
public final class ItemResult {
    private final String question;
    private final double mean;

    public ItemResult(String question, double mean) {
        this.question = Objects.requireNonNull(question, "question");
        this.mean = mean;
    }

    public String getQuestion() {
        return question;
    }

    public double getMean() {
        return mean;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ItemResult)) {
            return false;
        }
        ItemResult that = (ItemResult) o;
        return Double.compare(mean, that.mean) == 0 && question.equals(that.question);
    }

    @Override
    public int hashCode() {
        return Objects.hash(question, mean);
    }

    @Override
    public String toString() {
        return "ItemResult{" + question + ", " + mean + "}";
    }
}
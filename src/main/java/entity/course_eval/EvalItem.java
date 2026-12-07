package entity.course_eval;

import java.util.Objects;

/** One evaluation question, such as INS1 with its full text. */
public final class EvalItem {
    private final String id;
    private final String question;

    public EvalItem(String id, String question) {
        this.id = Objects.requireNonNull(id, "id");
        this.question = Objects.requireNonNull(question, "question");
    }

    public String getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EvalItem)) {
            return false;
        }
        EvalItem that = (EvalItem) o;
        return id.equals(that.id) && question.equals(that.question);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, question);
    }

    @Override
    public String toString() {
        return "EvalItem{" + id + ", " + question + "}";
    }
}
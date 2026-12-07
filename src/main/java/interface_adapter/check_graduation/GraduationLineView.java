package interface_adapter.check_graduation;

import java.util.List;
import java.util.Objects;

/**
 * One line of the graduation tree, as plain strings. {@code status} is {@code "met"}, {@code "not met"}, or
 * {@code "review"}. {@code reason} is empty if there's nothing to explain. {@code metBy} and {@code wouldBeMetBy} are
 * comma-separated lists of completed and planned courses, each with its term, such as {@code "CSC148H1 (Fall 2025)"},
 * or empty.
 */
public final class GraduationLineView {
    private final String label;
    private final String text;
    private final String status;
    private final String reason;
    private final String metBy;
    private final String wouldBeMetBy;
    private final List<GraduationLineView> children;

    /** Creates a line and its children. */
    public GraduationLineView(String label, String text, String status, String reason, String metBy,
            String wouldBeMetBy, List<GraduationLineView> children) {
        this.label = Objects.requireNonNull(label, "label");
        this.text = Objects.requireNonNull(text, "text");
        this.status = Objects.requireNonNull(status, "status");
        this.reason = Objects.requireNonNull(reason, "reason");
        this.metBy = Objects.requireNonNull(metBy, "metBy");
        this.wouldBeMetBy = Objects.requireNonNull(wouldBeMetBy, "wouldBeMetBy");
        this.children = List.copyOf(Objects.requireNonNull(children, "children"));
    }

    public String getLabel() {
        return label;
    }

    public String getText() {
        return text;
    }

    public String getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public String getMetBy() {
        return metBy;
    }

    public String getWouldBeMetBy() {
        return wouldBeMetBy;
    }

    public List<GraduationLineView> getChildren() {
        return children;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GraduationLineView)) {
            return false;
        }
        GraduationLineView that = (GraduationLineView) o;
        return label.equals(that.label) && text.equals(that.text) && status.equals(that.status)
                && reason.equals(that.reason) && metBy.equals(that.metBy) && wouldBeMetBy.equals(that.wouldBeMetBy)
                && children.equals(that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, text, status, reason, metBy, wouldBeMetBy, children);
    }

    @Override
    public String toString() {
        return "GraduationLineView{" + label + ": " + status + " \"" + text + "\", reason=" + reason
                + ", metBy=" + metBy + ", wouldBeMetBy=" + wouldBeMetBy + ", children=" + children + "}";
    }
}

package interface_adapter.build_timetable;

import java.util.Objects;
import java.util.Optional;

/**
 * One row of a section dropdown. Its code is empty for the "Choose a ..." row, which clears the choice.
 * {@link #toString()} returns the label, so a {@code JComboBox} can show it.
 */
public final class SectionItem {
    private final String code;
    private final String label;

    /** Creates a row. {@code code} is {@code null} for the row that clears the choice. */
    public SectionItem(String code, String label) {
        this.code = code;
        this.label = Objects.requireNonNull(label, "label");
    }

    public Optional<String> getCode() {
        return Optional.ofNullable(code);
    }

    public String getLabel() {
        return label;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SectionItem)) {
            return false;
        }
        SectionItem that = (SectionItem) o;
        return Objects.equals(code, that.code) && label.equals(that.label);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, label);
    }

    @Override
    public String toString() {
        return label;
    }
}

package interface_adapter.build_timetable;

import java.util.List;
import java.util.Objects;

/** One tab of the timetable: a term's label, such as {@code Fall 2026}, and its blocks. */
public final class TermGrid {
    private final String label;
    private final List<GridBlock> blocks;

    /** Creates a term's grid. */
    public TermGrid(String label, List<GridBlock> blocks) {
        this.label = Objects.requireNonNull(label, "label");
        this.blocks = List.copyOf(Objects.requireNonNull(blocks, "blocks"));
    }

    public String getLabel() {
        return label;
    }

    public List<GridBlock> getBlocks() {
        return blocks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TermGrid)) {
            return false;
        }
        TermGrid that = (TermGrid) o;
        return label.equals(that.label) && blocks.equals(that.blocks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, blocks);
    }

    @Override
    public String toString() {
        return "TermGrid{" + label + ", " + blocks + "}";
    }
}

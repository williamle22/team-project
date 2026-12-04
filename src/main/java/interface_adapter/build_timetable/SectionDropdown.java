package interface_adapter.build_timetable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * The section picker for one activity type of one planned course. {@code items} starts with a row that clears the
 * choice. {@code selected} is the index of the chosen row, or 0 if the plan has no choice or the chosen section is no
 * longer offered.
 */
public final class SectionDropdown {
    private final UUID plannedCourseId;
    private final String courseCode;
    private final String activityType;
    private final List<SectionItem> items;
    private final int selected;

    /**
     * Creates a dropdown.
     *
     * @throws IllegalArgumentException if {@code selected} isn't an index of {@code items}
     */
    public SectionDropdown(UUID plannedCourseId, String courseCode, String activityType, List<SectionItem> items,
                           int selected) {
        this.plannedCourseId = Objects.requireNonNull(plannedCourseId, "plannedCourseId");
        this.courseCode = Objects.requireNonNull(courseCode, "courseCode");
        this.activityType = Objects.requireNonNull(activityType, "activityType");
        this.items = List.copyOf(Objects.requireNonNull(items, "items"));
        if (selected < 0 || selected >= this.items.size()) {
            throw new IllegalArgumentException("selected must be an index of items: " + selected);
        }
        this.selected = selected;
    }

    public UUID getPlannedCourseId() {
        return plannedCourseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getActivityType() {
        return activityType;
    }

    public List<SectionItem> getItems() {
        return items;
    }

    public int getSelected() {
        return selected;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SectionDropdown)) {
            return false;
        }
        SectionDropdown that = (SectionDropdown) o;
        return selected == that.selected && plannedCourseId.equals(that.plannedCourseId)
                && courseCode.equals(that.courseCode) && activityType.equals(that.activityType)
                && items.equals(that.items);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plannedCourseId, courseCode, activityType, items, selected);
    }

    @Override
    public String toString() {
        return "SectionDropdown{" + courseCode + " " + activityType + ", " + plannedCourseId + ", items=" + items
                + ", selected=" + selected + "}";
    }
}

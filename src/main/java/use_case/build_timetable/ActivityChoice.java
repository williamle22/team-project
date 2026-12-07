package use_case.build_timetable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The sections a course offers for one activity type, such as {@code LEC}, and the one the plan chose. {@code chosen}
 * is empty if the plan has no choice, and it can name a section that's no longer offered.
 */
public final class ActivityChoice {
    private final String activityType;
    private final List<SectionOption> options;
    private final String chosen;

    /** Creates a choice. {@code chosen} is {@code null} if the plan has no choice. */
    public ActivityChoice(String activityType, List<SectionOption> options, String chosen) {
        this.activityType = Objects.requireNonNull(activityType, "activityType");
        this.options = List.copyOf(Objects.requireNonNull(options, "options"));
        this.chosen = chosen;
    }

    public String getActivityType() {
        return activityType;
    }

    public List<SectionOption> getOptions() {
        return options;
    }

    public Optional<String> getChosen() {
        return Optional.ofNullable(chosen);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActivityChoice)) {
            return false;
        }
        ActivityChoice that = (ActivityChoice) o;
        return activityType.equals(that.activityType) && options.equals(that.options)
                && Objects.equals(chosen, that.chosen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(activityType, options, chosen);
    }

    @Override
    public String toString() {
        return "ActivityChoice{" + activityType + ", chosen=" + chosen + ", options=" + options + "}";
    }
}

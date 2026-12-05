package use_case.remove_term_from_plan;

import java.util.Objects;
import java.util.UUID;

/** Identifies the plan and term to remove. */
public final class RemoveTermInputData {
    private final UUID planId;
    private final String season;
    private final int year;

    /** Creates a remove term input data. */
    public RemoveTermInputData(UUID planId, String season, int year) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.season = Objects.requireNonNull(season, "season");
        if (year < 1) {
            throw new IllegalArgumentException("year must be positive");
        }
        this.year = year;
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getSeason() {
        return season;
    }

    public int getYear() {
        return year;
    }
}

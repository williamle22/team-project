package use_case.add_term_to_plan;

import java.util.Objects;
import java.util.UUID;

/** Identifies the plan whose next term should be added. */
public final class AddTermToPlanInputData {
    private final UUID planId;
    private final String season;
    private final int year;

    /** Creates a add term to plan input data. */
    public AddTermToPlanInputData(UUID planId, String season, int year) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AddTermToPlanInputData)) {
            return false;
        }
        AddTermToPlanInputData that = (AddTermToPlanInputData) o;
        return planId.equals(that.planId) && season.equals(that.season) && year == that.year;
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, season, year);
    }

    @Override
    public String toString() {
        return "AddTermToPlanInputData{" + planId + ", " + season + " " + year + "}";
    }
}

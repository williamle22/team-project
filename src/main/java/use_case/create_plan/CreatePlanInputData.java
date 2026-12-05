package use_case.create_plan;

import entity.degree.DegreeType;
import java.util.Objects;

/** User-supplied settings for a new plan. */
public final class CreatePlanInputData {
    private final String name;
    private final DegreeType degree;

    /** Creates a create plan input data. */
    public CreatePlanInputData(String name, DegreeType degree) {
        this.name = Objects.requireNonNull(name, "name");
        this.degree = Objects.requireNonNull(degree, "degree");
    }

    public String getName() {
        return name;
    }

    public DegreeType getDegree() {
        return degree;
    }
}

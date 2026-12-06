package interface_adapter.manage_plans;

import java.util.Objects;
import java.util.UUID;

/** Display-ready plan entry for the planner selector. */
public final class PlanOption {
    private final UUID id;
    private final String name;

    /** Creates a plan option. */
    public PlanOption(UUID id, String name) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}

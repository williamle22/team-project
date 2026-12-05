package use_case;

import entity.plan.Plan;
import java.nio.file.Path;

public interface PlanFileGateway {

    Plan readPlanFile(Path file);

    void writePlanFile(Plan plan, Path file);
}

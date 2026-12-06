package use_case.import_export_plans;

import entity.plan.Plan;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import use_case.PlanFileGateway;
import use_case.PlanFormatException;
import use_case.PlanStorageException;

final class FakePlanFileGateway implements PlanFileGateway {
    private final Map<Path, Plan> files = new HashMap<>();
    private boolean throwFormatOnRead;
    private boolean throwStorageOnRead;
    private boolean throwStorageOnWrite;

    void putPlan(Path path, Plan plan) {
        files.put(Objects.requireNonNull(path), Objects.requireNonNull(plan));
    }

    Plan getPlan(Path path) {
        return files.get(path);
    }

    boolean containsPath(Path path) {
        return files.containsKey(path);
    }

    void setThrowFormatOnRead(boolean value) {
        this.throwFormatOnRead = value;
    }

    void setThrowStorageOnRead(boolean value) {
        this.throwStorageOnRead = value;
    }

    void setThrowStorageOnWrite(boolean value) {
        this.throwStorageOnWrite = value;
    }

    @Override
    public Plan readPlanFile(Path file) {
        if (throwFormatOnRead) {
            throw new PlanFormatException("Malformed plan file: " + file);
        }
        if (throwStorageOnRead) {
            throw new PlanStorageException("Failed to read plan file: " + file, null);
        }
        Plan plan = files.get(file);
        if (plan == null) {
            throw new PlanStorageException("File not found: " + file, null);
        }
        return plan;
    }

    @Override
    public void writePlanFile(Plan plan, Path file) {
        if (throwStorageOnWrite) {
            throw new PlanStorageException("Failed to write plan file: " + file, null);
        }
        files.put(Objects.requireNonNull(file), Objects.requireNonNull(plan));
    }
}

package data_access.plan;

import entity.plan.Plan;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.PlanFileGateway;
import use_case.PlanFormatException;
import use_case.PlanStorageException;

/** Reads and writes a single plan as a JSON file at any path, for import and export. */
public class JsonPlanFiles implements PlanFileGateway {
    private final PlanJsonMapper mapper;

    /** Creates a gateway that converts plans with {@code mapper}. */
    public JsonPlanFiles(PlanJsonMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    @Override
    public Plan readPlanFile(Path file) {
        Objects.requireNonNull(file, "file");
        String content;
        try {
            content = Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PlanStorageException("Failed to read plan file " + file, e);
        }
        try {
            return mapper.fromJson(new JSONObject(content));
        } catch (JSONException e) {
            throw new PlanFormatException("root: invalid JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public void writePlanFile(Plan plan, Path file) {
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(file, "file");
        Path parent = file.toAbsolutePath().getParent();
        try {
            Files.createDirectories(parent);
            Path tempFile = Files.createTempFile(parent, ".plan-", ".tmp");
            try {
                Files.writeString(tempFile, mapper.toJson(plan).toString(2), StandardCharsets.UTF_8);
                try {
                    Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException atomicNotSupported) {
                    Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (IOException e) {
            throw new PlanStorageException("Failed to write plan file " + file, e);
        }
    }
}

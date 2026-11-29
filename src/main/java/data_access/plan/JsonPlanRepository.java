package data_access.plan;

import entity.plan.Plan;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.PlanFileGateway;
import use_case.PlanFormatException;
import use_case.PlanRepository;
import use_case.PlanStorageException;
import use_case.PlanSummary;

public class JsonPlanRepository implements PlanRepository, PlanFileGateway {
    private final Path plansDir;
    private final PlanJsonMapper mapper;

    public JsonPlanRepository(Path plansDir, PlanJsonMapper mapper) {
        this.plansDir = Objects.requireNonNull(plansDir, "plansDir");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        ensureDirectory(this.plansDir);
    }

    @Override
    public Optional<Plan> findPlan(UUID id) {
        Objects.requireNonNull(id, "id");
        Path file = planFile(id);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        return Optional.of(readPlanFile(file));
    }

    @Override
    public List<PlanSummary> listPlans() {
        ensureDirectory(plansDir);
        List<PlanSummary> summaries = new ArrayList<>();
        try (Stream<Path> paths = Files.list(plansDir)) {
            paths.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".json"))
                    .forEach(path -> {
                        Plan plan = readPlanFile(path);
                        Instant lastModified = readLastModified(path);
                        summaries.add(new PlanSummary(plan.getId(), plan.getName(), lastModified));
                    });
        } catch (IOException e) {
            throw new PlanStorageException("Failed to list plans in " + plansDir, e);
        }
        summaries.sort(Comparator.comparing(PlanSummary::getLastModified).reversed());
        return summaries;
    }

    @Override
    public void save(Plan plan) {
        Objects.requireNonNull(plan, "plan");
        writePlanFile(plan, planFile(plan.getId()));
    }

    @Override
    public void delete(UUID id) {
        Objects.requireNonNull(id, "id");
        Path file = planFile(id);
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new PlanStorageException("Failed to delete plan " + id, e);
        }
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
            JSONObject json = new JSONObject(content);
            return mapper.fromJson(json);
        } catch (JSONException e) {
            throw new PlanFormatException("root: invalid JSON: " + e.getMessage(), e);
        }
    }

    @Override
    public void writePlanFile(Plan plan, Path file) {
        Objects.requireNonNull(plan, "plan");
        Objects.requireNonNull(file, "file");
        Path parent = file.getParent();
        if (parent != null) {
            ensureDirectory(parent);
        }
        String serialized = mapper.toJson(plan).toString(2);
        try {
            Path tempFile = Files.createTempFile(parent != null ? parent : file.toAbsolutePath().getParent(),
                    ".plan-", ".tmp");
            try {
                Files.writeString(tempFile, serialized, StandardCharsets.UTF_8);
                try {
                    Files.move(tempFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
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

    private Path planFile(UUID id) {
        return plansDir.resolve(id.toString() + ".json");
    }

    private Instant readLastModified(Path file) {
        try {
            return Files.getLastModifiedTime(file).toInstant();
        } catch (IOException e) {
            throw new PlanStorageException("Failed to read last modified time for " + file, e);
        }
    }

    private void ensureDirectory(Path dir) {
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new PlanStorageException("Failed to create directory " + dir, e);
        }
    }
}

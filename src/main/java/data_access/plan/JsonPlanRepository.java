package data_access.plan;

import entity.catalog.Section;
import entity.catalog.SessionPeriod;
import entity.degree.DegreeType;
import entity.grades.Assessment;
import entity.grades.CourseGrade;
import entity.plan.Plan;
import entity.plan.PlannedCourse;
import entity.plan.ProgramSelection;
import entity.plan.ProgramStatus;
import entity.plan.TransferCredit;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import entity.timetable.ActivityType;
import entity.timetable.TimetableChoice;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.PlanRepository;
import use_case.PlanStorageException;
import use_case.PlanSummary;

/** A {@link PlanRepository} that persists plans in a versioned JSON file. */
public final class JsonPlanRepository implements PlanRepository {
    private static final int FORMAT_VERSION = 1;

    private final Path file;
    private final Map<UUID, Plan> plans = new LinkedHashMap<>();
    private final Map<UUID, Instant> savedAt = new LinkedHashMap<>();

    /** Loads saved plans from {@code file}, or starts empty if the file doesn't exist. */
    public JsonPlanRepository(Path file) {
        this.file = file.toAbsolutePath();
        load();
    }

    @Override
    public synchronized Optional<Plan> findPlan(UUID id) {
        return Optional.ofNullable(plans.get(id)).map(Plan::copy);
    }

    @Override
    public synchronized List<PlanSummary> listPlans() {
        List<PlanSummary> summaries = new ArrayList<>();
        for (Plan plan : plans.values()) {
            summaries.add(new PlanSummary(plan.getId(), plan.getName(), savedAt.get(plan.getId())));
        }
        summaries.sort(Comparator.comparing(PlanSummary::getLastModified).reversed());
        return summaries;
    }

    @Override
    public synchronized void save(Plan plan) {
        Map<UUID, Plan> updatedPlans = new LinkedHashMap<>(plans);
        Map<UUID, Instant> updatedSavedAt = new LinkedHashMap<>(savedAt);
        updatedPlans.put(plan.getId(), plan.copy());
        updatedSavedAt.put(plan.getId(), Instant.now());
        persist(updatedPlans, updatedSavedAt);
        replaceContents(updatedPlans, updatedSavedAt);
    }

    @Override
    public synchronized void delete(UUID id) {
        if (!plans.containsKey(id)) {
            return;
        }
        Map<UUID, Plan> updatedPlans = new LinkedHashMap<>(plans);
        Map<UUID, Instant> updatedSavedAt = new LinkedHashMap<>(savedAt);
        updatedPlans.remove(id);
        updatedSavedAt.remove(id);
        persist(updatedPlans, updatedSavedAt);
        replaceContents(updatedPlans, updatedSavedAt);
    }

    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            JSONObject root = new JSONObject(Files.readString(file, StandardCharsets.UTF_8));
            int version = root.getInt("formatVersion");
            if (version != FORMAT_VERSION) {
                throw new IllegalArgumentException("Unsupported saved plan format version: " + version);
            }
            JSONArray savedPlans = root.getJSONArray("plans");
            for (int i = 0; i < savedPlans.length(); i++) {
                JSONObject savedPlan = savedPlans.getJSONObject(i);
                Plan plan = readPlan(savedPlan);
                if (plans.containsKey(plan.getId())) {
                    throw new IllegalArgumentException("Duplicate plan id: " + plan.getId());
                }
                plans.put(plan.getId(), plan);
                savedAt.put(plan.getId(), Instant.parse(savedPlan.getString("lastModified")));
            }
        } catch (IOException | RuntimeException exception) {
            throw new PlanStorageException("Couldn't read saved plans from " + file + ".", exception);
        }
    }

    private void persist(Map<UUID, Plan> updatedPlans, Map<UUID, Instant> updatedSavedAt) {
        Path parent = file.getParent();
        Path temporary = null;
        try {
            Files.createDirectories(parent);
            temporary = Files.createTempFile(parent, "plans-", ".tmp");
            JSONObject root = new JSONObject();
            root.put("formatVersion", FORMAT_VERSION);
            JSONArray savedPlans = new JSONArray();
            for (Plan plan : updatedPlans.values()) {
                savedPlans.put(writePlan(plan, updatedSavedAt.get(plan.getId())));
            }
            root.put("plans", savedPlans);
            Files.writeString(temporary, root.toString(2), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException exception) {
            throw new PlanStorageException("Couldn't save plans to " + file + ".", exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // A stale temporary file is harmless; keep the original save error if there was one.
                }
            }
        }
    }

    private void replaceContents(Map<UUID, Plan> updatedPlans, Map<UUID, Instant> updatedSavedAt) {
        plans.clear();
        plans.putAll(updatedPlans);
        savedAt.clear();
        savedAt.putAll(updatedSavedAt);
    }

    private static JSONObject writePlan(Plan plan, Instant lastModified) {
        final JSONObject json = new JSONObject();
        json.put("id", plan.getId().toString());
        json.put("name", plan.getName());
        json.put("degree", plan.getDegree().map(Enum::name).orElse(null));
        json.put("lastModified", lastModified.toString());

        JSONArray programs = new JSONArray();
        for (ProgramSelection program : plan.getPrograms()) {
            programs.put(new JSONObject().put("code", program.getCode()).put("status", program.getStatus().name()));
        }
        json.put("programs", programs);

        JSONArray terms = new JSONArray();
        for (AcademicTerm term : plan.getTerms()) {
            terms.put(new JSONObject().put("season", term.getSeason().name()).put("year", term.getYear()));
        }
        json.put("terms", terms);

        JSONArray courses = new JSONArray();
        for (PlannedCourse course : plan.getCourses()) {
            courses.put(writeCourse(course));
        }
        json.put("courses", courses);

        JSONArray transferCredits = new JSONArray();
        for (TransferCredit credit : plan.getTransferCredits()) {
            transferCredits.put(new JSONObject().put("code", credit.getCode()).put("weight", credit.getWeight()));
        }
        json.put("transferCredits", transferCredits);
        return json;
    }

    private static JSONObject writeCourse(PlannedCourse course) {
        Placement placement = course.getPlacement();
        final JSONObject json = new JSONObject()
                                        .put("id", course.getId().toString())
                                        .put("code", course.getCode())
                                        .put("crNcr", course.isCrNcr())
                                        .put("placement",
                                                new JSONObject()
                                                        .put("period", placement.getPeriod().name())
                                                        .put("year", placement.getYear())
                                                        .put("section", placement.getSection().name()));

        CourseGrade grade = course.getGrade();
        JSONObject gradeJson = new JSONObject();
        gradeJson.put("finalGrade", grade.getFinalGrade().isPresent() ? grade.getFinalGrade().get() : JSONObject.NULL);
        JSONArray assessments = new JSONArray();
        for (Assessment assessment : grade.getAssessments()) {
            JSONObject assessmentJson =
                    new JSONObject().put("name", assessment.getName()).put("weight", assessment.getWeight());
            assessmentJson.put(
                    "score", assessment.getScore().isPresent() ? assessment.getScore().get() : JSONObject.NULL);
            assessments.put(assessmentJson);
        }
        gradeJson.put("assessments", assessments);
        json.put("grade", gradeJson);

        if (course.getTimetable().isPresent()) {
            JSONObject timetable = new JSONObject();
            TimetableChoice choice = course.getTimetable().get();
            for (ActivityType type : ActivityType.values()) {
                choice.get(type).ifPresent(code -> timetable.put(type.name(), code));
            }
            json.put("timetable", timetable);
        } else {
            json.put("timetable", JSONObject.NULL);
        }
        return json;
    }

    private static Plan readPlan(JSONObject json) {
        final UUID id = UUID.fromString(json.getString("id"));
        final String name = json.getString("name");
        final DegreeType degree = json.isNull("degree") ? null : DegreeType.valueOf(json.getString("degree"));

        List<ProgramSelection> programs = new ArrayList<>();
        JSONArray programArray = json.getJSONArray("programs");
        for (int i = 0; i < programArray.length(); i++) {
            JSONObject program = programArray.getJSONObject(i);
            programs.add(new ProgramSelection(
                    program.getString("code"), ProgramStatus.valueOf(program.getString("status"))));
        }

        List<AcademicTerm> terms = new ArrayList<>();
        JSONArray termArray = json.getJSONArray("terms");
        for (int i = 0; i < termArray.length(); i++) {
            JSONObject term = termArray.getJSONObject(i);
            terms.add(new AcademicTerm(Season.valueOf(term.getString("season")), term.getInt("year")));
        }

        List<PlannedCourse> courses = new ArrayList<>();
        JSONArray courseArray = json.getJSONArray("courses");
        for (int i = 0; i < courseArray.length(); i++) {
            courses.add(readCourse(courseArray.getJSONObject(i)));
        }

        List<TransferCredit> transferCredits = new ArrayList<>();
        JSONArray creditArray = json.getJSONArray("transferCredits");
        for (int i = 0; i < creditArray.length(); i++) {
            JSONObject credit = creditArray.getJSONObject(i);
            transferCredits.add(new TransferCredit(credit.getString("code"), credit.getDouble("weight")));
        }
        return Plan.restore(id, name, degree, programs, terms, courses, transferCredits);
    }

    private static PlannedCourse readCourse(JSONObject json) {
        JSONObject placementJson = json.getJSONObject("placement");
        Placement placement = new Placement(SessionPeriod.valueOf(placementJson.getString("period")),
                placementJson.getInt("year"), Section.valueOf(placementJson.getString("section")));

        JSONObject gradeJson = json.getJSONObject("grade");
        Integer finalGrade = gradeJson.isNull("finalGrade") ? null : gradeJson.getInt("finalGrade");
        List<Assessment> assessments = new ArrayList<>();
        JSONArray assessmentArray = gradeJson.getJSONArray("assessments");
        for (int i = 0; i < assessmentArray.length(); i++) {
            JSONObject assessment = assessmentArray.getJSONObject(i);
            Double score = assessment.isNull("score") ? null : assessment.getDouble("score");
            assessments.add(new Assessment(assessment.getString("name"), assessment.getDouble("weight"), score));
        }
        CourseGrade grade = new CourseGrade(finalGrade, assessments);

        TimetableChoice timetable = null;
        if (!json.isNull("timetable")) {
            JSONObject timetableJson = json.getJSONObject("timetable");
            Map<ActivityType, String> choices = new LinkedHashMap<>();
            for (ActivityType type : ActivityType.values()) {
                if (timetableJson.has(type.name())) {
                    choices.put(type, timetableJson.getString(type.name()));
                }
            }
            timetable = new TimetableChoice(choices);
        }
        return new PlannedCourse(UUID.fromString(json.getString("id")), json.getString("code"), placement,
                json.getBoolean("crNcr"), grade, timetable);
    }
}

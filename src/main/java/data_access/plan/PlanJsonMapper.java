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
import entity.timetable.ActivityType;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import entity.timetable.TimetableChoice;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.PlanFormatException;

public class PlanJsonMapper {
    public static final int FORMAT_VERSION = 1;

    public JSONObject toJson(Plan plan) {
        JSONObject root = new JSONObject();
        root.put("format_version", FORMAT_VERSION);
        root.put("id", plan.getId().toString());
        root.put("name", plan.getName());
        root.put("degree", plan.getDegree().map(Enum::name).map(Object.class::cast).orElse(JSONObject.NULL));
        root.put("programs", writePrograms(plan.getPrograms()));
        root.put("terms", writeTerms(plan.getTerms()));
        root.put("transfer_credits", writeTransferCredits(plan.getTransferCredits()));
        root.put("courses", writeCourses(plan.getCourses()));
        return root;
    }

    public Plan fromJson(JSONObject json) {
        int version = readFormatVersion(json);
        if (version > FORMAT_VERSION) {
            throw new PlanFormatException("unsupported plan format version: " + version);
        }

        UUID id = readUuid(json, "id", "id");
        String name = readString(json, "name", "name");

        DegreeType degree = null;
        if (!json.isNull("degree")) {
            degree = parseEnum("degree", readString(json, "degree", "degree"), DegreeType.class);
        }

        List<ProgramSelection> programs = readPrograms(json, "programs");
        List<AcademicTerm> terms = readTerms(json, "terms");
        List<TransferCredit> transferCredits = readTransferCredits(json, "transfer_credits");
        List<PlannedCourse> courses = readCourses(json, "courses");

        try {
            return Plan.restore(id, name, degree, programs, terms, courses, transferCredits);
        } catch (IllegalArgumentException | JSONException e) {
            throw new PlanFormatException("plan: " + e.getMessage(), e);
        }
    }

    private int readFormatVersion(JSONObject json) {
        if (json == null || !json.has("format_version") || json.isNull("format_version")) {
            throw new PlanFormatException("unsupported plan format version: missing");
        }
        try {
            return json.getInt("format_version");
        } catch (JSONException e) {
            throw new PlanFormatException("unsupported plan format version: " + json.opt("format_version"), e);
        }
    }

    private JSONArray writePrograms(List<ProgramSelection> programs) {
        JSONArray arr = new JSONArray();
        for (ProgramSelection program : programs) {
            JSONObject obj = new JSONObject();
            obj.put("code", program.getCode());
            obj.put("status", program.getStatus().name());
            arr.put(obj);
        }
        return arr;
    }

    private JSONArray writeTerms(List<AcademicTerm> terms) {
        JSONArray arr = new JSONArray();
        for (AcademicTerm term : terms) {
            JSONObject obj = new JSONObject();
            obj.put("season", term.getSeason().name());
            obj.put("year", term.getYear());
            arr.put(obj);
        }
        return arr;
    }

    private JSONArray writeTransferCredits(List<TransferCredit> credits) {
        JSONArray arr = new JSONArray();
        for (TransferCredit credit : credits) {
            JSONObject obj = new JSONObject();
            obj.put("code", credit.getCode());
            obj.put("weight", credit.getWeight());
            arr.put(obj);
        }
        return arr;
    }

    private JSONArray writeCourses(List<PlannedCourse> courses) {
        JSONArray arr = new JSONArray();
        for (PlannedCourse course : courses) {
            JSONObject obj = new JSONObject();
            obj.put("id", course.getId().toString());
            obj.put("code", course.getCode());
            obj.put("placement", writePlacement(course.getPlacement()));
            obj.put("cr_ncr", course.isCrNcr());
            obj.put("grade", writeGrade(course.getGrade()));

            course.getTimetable().ifPresent(choice -> {
                Map<ActivityType, String> map = choice.asMap();
                if (!map.isEmpty()) {
                    JSONObject tt = new JSONObject();
                    for (Map.Entry<ActivityType, String> entry : map.entrySet()) {
                        tt.put(entry.getKey().name(), entry.getValue());
                    }
                    obj.put("timetable", tt);
                }
            });
            arr.put(obj);
        }
        return arr;
    }

    private JSONObject writePlacement(Placement placement) {
        JSONObject obj = new JSONObject();
        obj.put("period", placement.getPeriod().name());
        obj.put("year", placement.getYear());
        obj.put("section", placement.getSection().name());
        return obj;
    }

    private JSONObject writeGrade(CourseGrade grade) {
        JSONObject obj = new JSONObject();
        obj.put("final", grade.getFinalGrade().map(Object.class::cast).orElse(JSONObject.NULL));

        JSONArray assessments = new JSONArray();
        for (Assessment a : grade.getAssessments()) {
            JSONObject aObj = new JSONObject();
            aObj.put("name", a.getName());
            aObj.put("weight", a.getWeight());
            aObj.put("score", a.getScore().map(Object.class::cast).orElse(JSONObject.NULL));
            assessments.put(aObj);
        }
        obj.put("assessments", assessments);
        return obj;
    }

    private List<ProgramSelection> readPrograms(JSONObject parent, String key) {
        JSONArray arr = optionalArray(parent, key);
        List<ProgramSelection> out = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String path = key + "[" + i + "]";
            JSONObject obj = arrayObject(arr, i, path);
            String code = readString(obj, "code", path + ".code");
            ProgramStatus status = parseEnum(path + ".status", readString(obj, "status", path + ".status"),
                    ProgramStatus.class);
            try {
                out.add(new ProgramSelection(code, status));
            } catch (IllegalArgumentException | JSONException e) {
                throw new PlanFormatException(path + ": " + e.getMessage(), e);
            }
        }
        return out;
    }

    private List<AcademicTerm> readTerms(JSONObject parent, String key) {
        JSONArray arr = optionalArray(parent, key);
        List<AcademicTerm> out = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String path = key + "[" + i + "]";
            JSONObject obj = arrayObject(arr, i, path);
            Season season = parseEnum(path + ".season", readString(obj, "season", path + ".season"), Season.class);
            int year = readInt(obj, "year", path + ".year");
            try {
                out.add(new AcademicTerm(season, year));
            } catch (IllegalArgumentException | JSONException e) {
                throw new PlanFormatException(path + ": " + e.getMessage(), e);
            }
        }
        return out;
    }

    private List<TransferCredit> readTransferCredits(JSONObject parent, String key) {
        JSONArray arr = optionalArray(parent, key);
        List<TransferCredit> out = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String path = key + "[" + i + "]";
            JSONObject obj = arrayObject(arr, i, path);
            String code = readString(obj, "code", path + ".code");
            double weight = readDouble(obj, "weight", path + ".weight");
            try {
                out.add(new TransferCredit(code, weight));
            } catch (IllegalArgumentException | JSONException e) {
                throw new PlanFormatException(path + ": " + e.getMessage(), e);
            }
        }
        return out;
    }

    private List<PlannedCourse> readCourses(JSONObject parent, String key) {
        JSONArray arr = optionalArray(parent, key);
        List<PlannedCourse> out = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String path = key + "[" + i + "]";
            JSONObject obj = arrayObject(arr, i, path);
            out.add(readCourse(obj, path));
        }
        return out;
    }

    private PlannedCourse readCourse(JSONObject obj, String path) {
        UUID id = readUuid(obj, "id", path + ".id");
        String code = readString(obj, "code", path + ".code");
        Placement placement = readPlacement(readObject(obj, "placement", path + ".placement"), path + ".placement");
        boolean crNcr = obj.optBoolean("cr_ncr", false);

        CourseGrade grade = CourseGrade.empty();
        if (!obj.isNull("grade")) {
            grade = readGrade(readObject(obj, "grade", path + ".grade"), path + ".grade");
        }

        TimetableChoice timetable = null;
        if (!obj.isNull("timetable")) {
            JSONObject ttObj = readObject(obj, "timetable", path + ".timetable");
            Map<ActivityType, String> choices = new EnumMap<>(ActivityType.class);
            for (String activityKey : ttObj.keySet()) {
                String ttPath = path + ".timetable." + activityKey;
                ActivityType type = parseEnum(ttPath, activityKey, ActivityType.class);
                choices.put(type, readString(ttObj, activityKey, ttPath));
            }
            timetable = new TimetableChoice(choices);
        }

        try {
            return new PlannedCourse(id, code, placement, crNcr, grade, timetable);
        } catch (IllegalArgumentException | JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private Placement readPlacement(JSONObject obj, String path) {
        SessionPeriod period = parseEnum(path + ".period", readString(obj, "period", path + ".period"),
                SessionPeriod.class);
        int year = readInt(obj, "year", path + ".year");
        Section section = parseEnum(path + ".section", readString(obj, "section", path + ".section"), Section.class);
        try {
            return new Placement(period, year, section);
        } catch (IllegalArgumentException | JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private CourseGrade readGrade(JSONObject obj, String path) {
        Integer finalScore = obj.isNull("final") ? null : readInt(obj, "final", path + ".final");
        JSONArray arr = optionalArray(obj, "assessments");
        List<Assessment> assessments = new ArrayList<>(arr.length());
        for (int i = 0; i < arr.length(); i++) {
            String aPath = path + ".assessments[" + i + "]";
            JSONObject aObj = arrayObject(arr, i, aPath);
            String name = readString(aObj, "name", aPath + ".name");
            double weight = readDouble(aObj, "weight", aPath + ".weight");
            Double score = aObj.isNull("score") ? null : readDouble(aObj, "score", aPath + ".score");
            try {
                assessments.add(new Assessment(name, weight, score));
            } catch (IllegalArgumentException | JSONException e) {
                throw new PlanFormatException(aPath + ": " + e.getMessage(), e);
            }
        }
        try {
            return new CourseGrade(finalScore, assessments);
        } catch (IllegalArgumentException | JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private JSONArray optionalArray(JSONObject parent, String key) {
        JSONArray arr = parent.optJSONArray(key);
        if (arr == null) {
            if (parent.has(key) && !parent.isNull(key)) {
                throw new PlanFormatException(key + ": expected JSON array");
            }
            return new JSONArray();
        }
        return arr;
    }

    private JSONObject readObject(JSONObject parent, String key, String path) {
        try {
            return parent.getJSONObject(key);
        } catch (JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private JSONObject arrayObject(JSONArray arr, int index, String path) {
        try {
            return arr.getJSONObject(index);
        } catch (JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private String readString(JSONObject obj, String key, String path) {
        if (!obj.has(key) || obj.isNull(key)) {
            throw new PlanFormatException(path + ": missing required string");
        }
        try {
            return obj.getString(key);
        } catch (JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private int readInt(JSONObject obj, String key, String path) {
        try {
            return obj.getInt(key);
        } catch (JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private double readDouble(JSONObject obj, String key, String path) {
        try {
            return obj.getDouble(key);
        } catch (JSONException e) {
            throw new PlanFormatException(path + ": " + e.getMessage(), e);
        }
    }

    private UUID readUuid(JSONObject obj, String key, String path) {
        String raw = readString(obj, key, path);
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new PlanFormatException(path + ": invalid UUID '" + raw + "'", e);
        }
    }

    private <E extends Enum<E>> E parseEnum(String path, String raw, Class<E> enumType) {
        try {
            return Enum.valueOf(enumType, raw);
        } catch (IllegalArgumentException e) {
            throw new PlanFormatException(path + ": unknown value '" + raw + "'", e);
        }
    }
}
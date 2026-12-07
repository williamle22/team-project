package data_access.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.PlanFormatException;

class PlanJsonMapperTest {

    private PlanJsonMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PlanJsonMapper();
    }

    private Plan samplePlan(UUID id) {
        Placement placement = new Placement(SessionPeriod.FALL_WINTER, 2026, Section.F);
        Assessment lab = new Assessment("Lab 1", 10.0, 95.0);
        Assessment exam = new Assessment("Final", 40.0, null);
        CourseGrade grade = new CourseGrade(88, List.of(lab, exam));

        Map<ActivityType, String> choices = new EnumMap<>(ActivityType.class);
        choices.put(ActivityType.LEC, "LEC0101");
        TimetableChoice timetable = new TimetableChoice(choices);

        PlannedCourse course = new PlannedCourse(
                UUID.randomUUID(),
                "CSC207H1",
                placement,
                false,
                grade,
                timetable
        );

        return Plan.restore(
                id,
                "CS Plan",
                DegreeType.HBSC,
                List.of(new ProgramSelection("ASMAJ0001", ProgramStatus.ENROLLED)),
                List.of(new AcademicTerm(Season.FALL, 2026)),
                List.of(course),
                List.of(new TransferCredit("AP_CALC", 0.5))
        );
    }

    @Test
    void roundTripSerializationAndDeserializationPreservesPlan() {
        UUID id = UUID.randomUUID();
        Plan original = samplePlan(id);

        JSONObject json = mapper.toJson(original);
        Plan restored = mapper.fromJson(json);

        assertEquals(original.getId(), restored.getId());
        assertEquals(original.getName(), restored.getName());
        assertEquals(original.getDegree(), restored.getDegree());
        assertEquals(original.getPrograms(), restored.getPrograms());
        assertEquals(original.getTerms(), restored.getTerms());
        assertEquals(original.getTransferCredits(), restored.getTransferCredits());
        assertEquals(original.getCourses().size(), restored.getCourses().size());
    }

    @Test
    void fromJsonHandlesNullDegreeAndOptionalFields() {
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();

        JSONObject placement = new JSONObject()
                .put("period", "FALL_WINTER")
                .put("year", 2026)
                .put("section", "F");

        JSONObject course = new JSONObject()
                .put("id", courseId.toString())
                .put("code", "MAT235Y1")
                .put("placement", placement)
                .put("grade", JSONObject.NULL);

        JSONObject fallTerm = new JSONObject()
                .put("season", "FALL")
                .put("year", 2026);

        JSONObject root = new JSONObject()
                .put("format_version", PlanJsonMapper.FORMAT_VERSION)
                .put("id", id.toString())
                .put("name", "Minimal Plan")
                .put("degree", JSONObject.NULL)
                .put("terms", new JSONArray().put(fallTerm))
                .put("courses", new JSONArray().put(course));

        Plan plan = mapper.fromJson(root);

        assertNotNull(plan);
        assertTrue(plan.getDegree().isEmpty());
        assertTrue(plan.getPrograms().isEmpty());
        assertEquals(1, plan.getTerms().size());
        assertTrue(plan.getTransferCredits().isEmpty());
        assertEquals(1, plan.getCourses().size());
        assertEquals(CourseGrade.empty(), plan.getCourses().get(0).getGrade());
        assertTrue(plan.getCourses().get(0).getTimetable().isEmpty());
    }

    @Test
    void fromJsonThrowsWhenFormatVersionMissingOrUnsupported() {
        JSONObject missingVersion = new JSONObject()
                .put("id", UUID.randomUUID().toString())
                .put("name", "Plan");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(missingVersion));

        JSONObject nonIntVersion = new JSONObject()
                .put("format_version", "bad")
                .put("id", UUID.randomUUID().toString())
                .put("name", "Plan");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(nonIntVersion));

        JSONObject futureVersion = new JSONObject()
                .put("format_version", PlanJsonMapper.FORMAT_VERSION + 1)
                .put("id", UUID.randomUUID().toString())
                .put("name", "Plan");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(futureVersion));
    }

    @Test
    void fromJsonThrowsOnInvalidUuidEnumOrArrayType() {
        JSONObject badUuid = new JSONObject()
                .put("format_version", PlanJsonMapper.FORMAT_VERSION)
                .put("id", "not-a-uuid")
                .put("name", "Plan");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(badUuid));

        JSONObject badDegree = new JSONObject()
                .put("format_version", PlanJsonMapper.FORMAT_VERSION)
                .put("id", UUID.randomUUID().toString())
                .put("name", "Plan")
                .put("degree", "NOT_A_DEGREE");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(badDegree));

        JSONObject nonArrayPrograms = new JSONObject()
                .put("format_version", PlanJsonMapper.FORMAT_VERSION)
                .put("id", UUID.randomUUID().toString())
                .put("name", "Plan")
                .put("programs", "not-an-array");
        assertThrows(PlanFormatException.class, () -> mapper.fromJson(nonArrayPrograms));
    }
}

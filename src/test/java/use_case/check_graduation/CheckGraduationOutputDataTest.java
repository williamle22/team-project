package use_case.check_graduation;

import nl.jqno.equalsverifier.EqualsVerifier;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static entity.evaluation.Status.MET;
import static entity.evaluation.Status.NOT_MET;
import static entity.evaluation.Status.REVIEW;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckGraduationOutputDataTest {
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final RowLine DEGREE = new RowLine("Degree", "Honours Bachelor of Science", NOT_MET, null,
            List.of(), List.of());
    private static final RowLine COMBINATION = new RowLine("Programs", "1 Specialist", MET, null, List.of(),
            List.of());
    private static final ProgramSummary PROGRAM = new ProgramSummary("ASSPE1689", "CS Specialist", COMBINATION,
            COMBINATION, List.of());

    private static CheckGraduationOutputData output(boolean projected, List<String> warnings,
                                                    List<ProgramSummary> programs) {
        return new CheckGraduationOutputData(ID, projected, REVIEW, DEGREE, COMBINATION, warnings,
                List.of("degree note"), programs, List.of("CSC108H1"), Map.of("CSC108H1", "Fall 2025"));
    }

    @Test
    void gettersReturnConstructorValues() {
        CheckGraduationOutputData o = output(true, List.of("note"), List.of(PROGRAM));

        assertEquals(ID, o.getPlanId());
        assertTrue(o.isProjected());
        assertFalse(output(false, List.of(), List.of()).isProjected());
        assertEquals(REVIEW, o.getOverall());
        assertSame(DEGREE, o.getDegree());
        assertSame(COMBINATION, o.getCombination());
        assertEquals(List.of("note"), o.getWarnings());
        assertEquals(List.of("degree note"), o.getDegreeNotes());
        assertEquals(List.of(PROGRAM), o.getPrograms());
        assertEquals(List.of("CSC108H1"), o.getCompleted());
        assertEquals(Map.of("CSC108H1", "Fall 2025"), o.getPlacements());
    }

    @Test
    void copiesLists() {
        List<String> warnings = new ArrayList<>(List.of("note"));
        List<String> degreeNotes = new ArrayList<>(List.of("degree note"));
        List<ProgramSummary> programs = new ArrayList<>(List.of(PROGRAM));
        List<String> completed = new ArrayList<>(List.of("CSC108H1"));
        Map<String, String> placements = new HashMap<>(Map.of("CSC108H1", "Fall 2025"));
        CheckGraduationOutputData o = new CheckGraduationOutputData(ID, true, REVIEW, DEGREE, COMBINATION, warnings,
                degreeNotes, programs, completed, placements);

        warnings.add("other");
        degreeNotes.add("other");
        programs.add(PROGRAM);
        completed.add("CSC148H1");
        placements.put("CSC148H1", "Winter 2026");

        assertEquals(List.of("note"), o.getWarnings());
        assertEquals(List.of("degree note"), o.getDegreeNotes());
        assertEquals(List.of(PROGRAM), o.getPrograms());
        assertEquals(List.of("CSC108H1"), o.getCompleted());
        assertThrows(UnsupportedOperationException.class, () -> o.getWarnings().add("other"));
        assertThrows(UnsupportedOperationException.class, () -> o.getDegreeNotes().add("other"));
        assertThrows(UnsupportedOperationException.class, () -> o.getPrograms().add(PROGRAM));
        assertThrows(UnsupportedOperationException.class, () -> o.getCompleted().add("other"));
        assertEquals(Map.of("CSC108H1", "Fall 2025"), o.getPlacements());
        assertThrows(UnsupportedOperationException.class, () -> o.getPlacements().put("a", "b"));
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(null, true, MET, DEGREE,
                COMBINATION, List.of(), List.of(), List.of(), List.of(), Map.of()));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, null, DEGREE,
                COMBINATION, List.of(), List.of(), List.of(), List.of(), Map.of()));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, MET, null,
                COMBINATION, List.of(), List.of(), List.of(), List.of(), Map.of()));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, MET, DEGREE,
                null, List.of(), List.of(), List.of(), List.of(), Map.of()));
        assertThrows(NullPointerException.class, () -> output(true, null, List.of()));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, MET, DEGREE,
                COMBINATION, List.of(), null, List.of(), List.of(), Map.of()));
        assertThrows(NullPointerException.class, () -> output(true, List.of(), null));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, MET, DEGREE,
                COMBINATION, List.of(), List.of(), List.of(), null, Map.of()));
        assertThrows(NullPointerException.class, () -> new CheckGraduationOutputData(ID, true, MET, DEGREE,
                COMBINATION, List.of(), List.of(), List.of(), List.of(), null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(CheckGraduationOutputData.class)
                .withPrefabValues(RowLine.class, DEGREE, COMBINATION)
                .withNonnullFields("planId", "overall", "degree", "combination", "warnings", "degreeNotes", "programs",
                        "completed", "placements")
                .verify();
    }

    @Test
    void toStringShowsModeAndStatuses() {
        assertEquals("CheckGraduationOutputData{" + ID + ", whole plan, REVIEW, degree=NOT_MET, combination=MET, "
                + "programs=[], warnings=[note], degreeNotes=[degree note], completed=[CSC108H1], "
                + "placements={CSC108H1=Fall 2025}}",
                output(true, List.of("note"), List.of()).toString());
        assertTrue(output(false, List.of(), List.of()).toString().contains(", completed only, "));
    }
}

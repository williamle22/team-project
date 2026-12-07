package interface_adapter.record_grades;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeRowTest {

    @Test
    void gettersAndToStringWorkAsExpected() {
        UUID id = UUID.randomUUID();
        GradeRow row = new GradeRow(id, "CSC207H1", "2026 Fall", "92", "A+", true);

        assertEquals(id, row.getId());
        assertEquals("CSC207H1", row.getCode());
        assertEquals("2026 Fall", row.getTerm());
        assertEquals("92", row.getGrade());
        assertEquals("A+", row.getLetter());
        assertTrue(row.isCrNcr());

        String text = row.toString();
        assertTrue(text.contains("CSC207H1"));
        assertTrue(text.contains("2026 Fall"));
        assertTrue(text.contains("92"));
        assertTrue(text.contains("A+"));
        assertTrue(text.contains("true"));
    }

    @Test
    void nullConstructorArgumentsThrowNullPointerException() {
        UUID id = UUID.randomUUID();

        assertThrows(NullPointerException.class,
                () -> new GradeRow(null, "CSC207H1", "2026 Fall", "90", "A+", false));
        assertThrows(NullPointerException.class,
                () -> new GradeRow(id, null, "2026 Fall", "90", "A+", false));
        assertThrows(NullPointerException.class,
                () -> new GradeRow(id, "CSC207H1", null, "90", "A+", false));
        assertThrows(NullPointerException.class,
                () -> new GradeRow(id, "CSC207H1", "2026 Fall", null, "A+", false));
        assertThrows(NullPointerException.class,
                () -> new GradeRow(id, "CSC207H1", "2026 Fall", "90", null, false));
    }

    @Test
    void equalsAndHashCodeCoverAllFieldsAndBranches() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        GradeRow base = new GradeRow(id1, "CSC207H1", "2026 Fall", "85", "A", false);
        GradeRow equalCopy = new GradeRow(id1, "CSC207H1", "2026 Fall", "85", "A", false);
        GradeRow diffId = new GradeRow(id2, "CSC207H1", "2026 Fall", "85", "A", false);
        GradeRow diffCode = new GradeRow(id1, "MAT235Y1", "2026 Fall", "85", "A", false);
        GradeRow diffTerm = new GradeRow(id1, "CSC207H1", "2027 Winter", "85", "A", false);
        GradeRow diffGrade = new GradeRow(id1, "CSC207H1", "2026 Fall", "80", "A", false);
        GradeRow diffLetter = new GradeRow(id1, "CSC207H1", "2026 Fall", "85", "A-", false);
        GradeRow diffCrNcr = new GradeRow(id1, "CSC207H1", "2026 Fall", "85", "A", true);

        assertEquals(base, base);
        assertEquals(base, equalCopy);
        assertEquals(base.hashCode(), equalCopy.hashCode());
        assertNotEquals(base, diffId);
        assertNotEquals(base, diffCode);
        assertNotEquals(base, diffTerm);
        assertNotEquals(base, diffGrade);
        assertNotEquals(base, diffLetter);
        assertNotEquals(base, diffCrNcr);
        assertNotEquals(base, "not a row");
        assertNotEquals(base, null);

        EqualsVerifier.forClass(GradeRow.class)
                .suppress(Warning.NULL_FIELDS)
                .verify();
    }
}

package data_access.course_eval;

import entity.course_eval.CourseEvals;
import entity.course_eval.SectionEval;
import entity.term.AcademicTerm;
import entity.term.Season;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.view_course_evals.CourseEvalUnavailableException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteCourseEvalReaderTest {
    @TempDir
    Path tempDir;

    private Path dbFile;

    @BeforeEach
    void setUp() throws SQLException {
        dbFile = tempDir.resolve("dgx.db");
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile.toAbsolutePath());
             Statement statement = conn.createStatement()) {
            statement.executeUpdate("CREATE TABLE eval_items (id TEXT, question TEXT, position INTEGER)");
            statement.executeUpdate("CREATE TABLE course_evals (code TEXT, year INTEGER, term TEXT, "
                    + "section TEXT, last_name TEXT, first_name TEXT, invited INTEGER, responses INTEGER, "
                    + "scores TEXT)");
            statement.executeUpdate("INSERT INTO eval_items VALUES ('INS2', 'Second question', 2)");
            statement.executeUpdate("INSERT INTO eval_items VALUES ('INS1', 'First question', 1)");
            insertSection(conn, "CSC207H1", 2025, "Fall", "LEC0101", "Lee", "Ann", 161, 49,
                    "{\"INS1\":3.5,\"ARTSC3\":4.0}");
            insertSection(conn, "CSC207H1", 2024, "Winter", "LEC0201", "Park", "Sam", 0, 20, "{\"INS1\":4.5}");
        }
    }

    private static void insertSection(Connection conn, String code, int year, String term, String section,
                                      String last, String first, int invited, int responses, String scores)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO course_evals VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, code);
            ps.setInt(2, year);
            ps.setString(3, term);
            ps.setString(4, section);
            ps.setString(5, last);
            ps.setString(6, first);
            ps.setInt(7, invited);
            ps.setInt(8, responses);
            ps.setString(9, scores);
            ps.executeUpdate();
        }
    }

    @Test
    void courseWithRows() {
        CourseEvals evals = new SqliteCourseEvalReader(dbFile).findEvals("CSC207H1");

        assertEquals("First question", evals.getItems().get(0).getQuestion());
        assertEquals("Second question", evals.getItems().get(1).getQuestion());
        assertEquals(2, evals.getSections().size());

        SectionEval newest = evals.getSections().get(0);
        assertEquals(new AcademicTerm(Season.FALL, 2025), newest.getTerm());
        assertEquals("LEC0101", newest.getSection());
        assertEquals("Ann Lee", newest.getInstructor());
        assertEquals(161, newest.getInvited());
        assertEquals(49, newest.getResponses());
        assertEquals(3.5, newest.score("INS1").getAsDouble());
        assertEquals(4.0, newest.score("ARTSC3").getAsDouble());
    }

    @Test
    void courseWithoutRowsIsEmptyButKeepsItems() {
        CourseEvals evals = new SqliteCourseEvalReader(dbFile).findEvals("MAT137Y1");

        assertTrue(evals.isEmpty());
        assertEquals(2, evals.getItems().size());
    }

    @Test
    void missingFileIsUnavailable() {
        SqliteCourseEvalReader reader = new SqliteCourseEvalReader(tempDir.resolve("nothing.db"));

        assertThrows(CourseEvalUnavailableException.class, () -> reader.findEvals("CSC207H1"));
    }

    @Test
    void fileWithoutEvaluationTablesIsUnavailable() throws SQLException {
        Path oldFile = tempDir.resolve("old.db");
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + oldFile.toAbsolutePath());
             Statement statement = conn.createStatement()) {
            statement.executeUpdate("CREATE TABLE courses (code TEXT)");
        }

        assertThrows(CourseEvalUnavailableException.class,
                () -> new SqliteCourseEvalReader(oldFile).findEvals("CSC207H1"));
    }
}

package data_access.course_eval;

import entity.course_eval.CourseEvals;
import entity.course_eval.EvalItem;
import entity.course_eval.SectionEval;
import entity.term.AcademicTerm;
import entity.term.Season;
import org.json.JSONException;
import org.json.JSONObject;
import org.sqlite.SQLiteConfig;
import use_case.view_course_evals.CourseEvalReader;
import use_case.view_course_evals.CourseEvalUnavailableException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads course evaluations from the {@code eval_items} and {@code course_evals} tables of the database file that
 * Use Case 1 downloads. The file is missing until the first catalog sync finishes, and an old file has no
 * evaluation tables. Both cases throw {@link CourseEvalUnavailableException}.
 */
public final class SqliteCourseEvalReader implements CourseEvalReader {
    private final Path dbFile;

    public SqliteCourseEvalReader(Path dbFile) {
        this.dbFile = dbFile;
    }

    @Override
    public CourseEvals findEvals(String courseCode) {
        SQLiteConfig config = new SQLiteConfig();
        config.setReadOnly(true);
        try (Connection conn = config.createConnection("jdbc:sqlite:" + dbFile.toAbsolutePath())) {
            List<EvalItem> items = loadItems(conn);
            List<SectionEval> sections = loadSections(conn, courseCode);
            return new CourseEvals(courseCode, items, sections);
        } catch (SQLException | JSONException e) {
            throw new CourseEvalUnavailableException("could not read " + dbFile, e);
        }
    }

    private static List<EvalItem> loadItems(Connection conn) throws SQLException {
        List<EvalItem> items = new ArrayList<>();
        try (Statement statement = conn.createStatement();
             ResultSet rs = statement.executeQuery("SELECT id, question FROM eval_items ORDER BY position")) {
            while (rs.next()) {
                items.add(new EvalItem(rs.getString("id"), rs.getString("question")));
            }
        }
        return items;
    }

    private static List<SectionEval> loadSections(Connection conn, String courseCode) throws SQLException {
        String sql = "SELECT year, term, section, first_name, last_name, invited, responses, scores "
                + "FROM course_evals WHERE code = ? ORDER BY section, last_name";
        List<SectionEval> sections = new ArrayList<>();
        try (PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, courseCode);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    sections.add(toSection(courseCode, rs));
                }
            }
        }
        return sections;
    }

    private static SectionEval toSection(String courseCode, ResultSet rs) throws SQLException {
        AcademicTerm term = new AcademicTerm(Season.valueOf(rs.getString("term").toUpperCase(Locale.ROOT)),
                rs.getInt("year"));
        String instructor = rs.getString("first_name") + " " + rs.getString("last_name");

        JSONObject json = new JSONObject(rs.getString("scores"));
        Map<String, Double> scores = new HashMap<>();
        for (String id : json.keySet()) {
            scores.put(id, json.getDouble(id));
        }

        return new SectionEval(courseCode, term, rs.getString("section"), instructor, rs.getInt("invited"),
                rs.getInt("responses"), scores);
    }
}
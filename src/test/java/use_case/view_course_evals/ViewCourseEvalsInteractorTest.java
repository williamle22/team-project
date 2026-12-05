package use_case.view_course_evals;

import entity.course_eval.CourseEvals;
import entity.course_eval.EvalItem;
import entity.course_eval.SectionEval;
import entity.term.AcademicTerm;
import entity.term.Season;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewCourseEvalsInteractorTest {
    private static final String CODE = "CSC207H1";
    private static final List<EvalItem> ITEMS = List.of(new EvalItem("INS1", "Q1"), new EvalItem("INS2", "Q2"),
            new EvalItem("ARTSC3", "Recommend"));

    private FakeCourseEvalReader reader;
    private RecordingPresenter presenter;
    private ViewCourseEvalsInteractor interactor;

    @BeforeEach
    void setUp() {
        reader = new FakeCourseEvalReader();
        presenter = new RecordingPresenter();
        interactor = new ViewCourseEvalsInteractor(reader, presenter);
    }

    private static SectionEval section(int year, String section, int invited, int responses,
                                       Map<String, Double> scores) {
        return new SectionEval(CODE, new AcademicTerm(Season.FALL, year), section, "A B", invited, responses,
                scores);
    }

    private void show(SectionEval... sections) {
        reader.evals.put(CODE, new CourseEvals(CODE, ITEMS, List.of(sections)));
        interactor.execute(new ViewCourseEvalsInputData(CODE));
    }

    @Test
    void unavailableFails() {
        reader.fail = true;

        interactor.execute(new ViewCourseEvalsInputData(CODE));

        assertEquals("Course evaluations couldn't be loaded: disk error", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void noDataPresentsNoData() {
        interactor.execute(new ViewCourseEvalsInputData(CODE));

        assertEquals(CODE, presenter.noDataCode);
        assertNull(presenter.success);
        assertNull(presenter.failure);
    }

    @Test
    void itemsHaveWeightedMeans() {
        show(section(2025, "LEC0101", 120, 100, Map.of("INS1", 4.0, "ARTSC3", 4.5)),
                section(2024, "LEC0101", 12, 10, Map.of("INS1", 2.0)));

        List<ItemResult> items = presenter.success.getItems();
        assertEquals(2, items.size());
        assertEquals("Q1", items.get(0).getQuestion());
        assertEquals(3.82, items.get(0).getMean(), 0.005);
        assertEquals("Recommend", items.get(1).getQuestion());
        assertEquals(4.5, items.get(1).getMean());
    }

    @Test
    void itemNobodyAnsweredIsLeftOut() {
        show(section(2025, "LEC0101", 10, 5, Map.of("INS1", 3.0)));

        assertEquals(1, presenter.success.getItems().size());
        assertEquals("Q1", presenter.success.getItems().get(0).getQuestion());
    }

    @Test
    void sectionsNewestFirst() {
        show(section(2023, "LEC0201", 50, 20, Map.of()),
                section(2025, "LEC0101", 161, 49, Map.of("ARTSC3", 4.1)));

        String fall2025 = new AcademicTerm(Season.FALL, 2025).toString();
        String fall2023 = new AcademicTerm(Season.FALL, 2023).toString();
        assertEquals(List.of(
                        new SectionResult(fall2025, "LEC0101", "A B", 161, 49, OptionalDouble.of(4.1)),
                        new SectionResult(fall2023, "LEC0201", "A B", 50, 20, OptionalDouble.empty())),
                presenter.success.getSections());
        assertEquals(CODE, presenter.success.getCourseCode());
    }

    @Test
    void sectionWithoutRecommend() {
        show(section(2025, "LEC0101", 10, 5, Map.of("INS1", 3.0)));

        assertTrue(presenter.success.getSections().get(0).getRecommend().isEmpty());
    }

    private static final class FakeCourseEvalReader implements CourseEvalReader {
        final Map<String, CourseEvals> evals = new HashMap<>();
        boolean fail;

        @Override
        public CourseEvals findEvals(String courseCode) {
            if (fail) {
                throw new CourseEvalUnavailableException("disk error", new RuntimeException("cause"));
            }
            return evals.getOrDefault(courseCode, new CourseEvals(courseCode, ITEMS, List.of()));
        }
    }

    private static final class RecordingPresenter implements ViewCourseEvalsOutputBoundary {
        ViewCourseEvalsOutputData success;
        String noDataCode;
        String failure;

        @Override
        public void prepareSuccessView(ViewCourseEvalsOutputData data) {
            success = data;
        }

        @Override
        public void prepareNoDataView(String courseCode) {
            noDataCode = courseCode;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }
}
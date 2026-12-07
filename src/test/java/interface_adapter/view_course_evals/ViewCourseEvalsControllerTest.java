package interface_adapter.view_course_evals;

import org.junit.jupiter.api.Test;
import use_case.view_course_evals.ViewCourseEvalsInputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewCourseEvalsControllerTest {
    @Test
    void passesCodeToInteractor() {
        List<ViewCourseEvalsInputData> received = new ArrayList<>();
        ViewCourseEvalsController controller = new ViewCourseEvalsController(received::add);

        controller.execute("CSC207H1");

        assertEquals(List.of(new ViewCourseEvalsInputData("CSC207H1")), received);
    }
}

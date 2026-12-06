package interface_adapter.view_course_details;

import org.junit.jupiter.api.Test;
import use_case.view_course_details.ViewCourseDetailsInputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ViewCourseDetailsControllerTest {
    @Test
    void passesCodeToInteractor() {
        List<ViewCourseDetailsInputData> received = new ArrayList<>();
        ViewCourseDetailsController controller = new ViewCourseDetailsController(received::add);

        controller.execute("CSC207H1");

        assertEquals(List.of(new ViewCourseDetailsInputData("CSC207H1")), received);
    }
}
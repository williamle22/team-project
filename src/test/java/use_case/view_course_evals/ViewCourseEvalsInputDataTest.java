package use_case.view_course_evals;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewCourseEvalsInputDataTest {
    @Test
    void keepsCourseCode() {
        assertEquals("CSC207H1", new ViewCourseEvalsInputData("CSC207H1").getCourseCode());
    }

    @Test
    void rejectsNullCode() {
        assertThrows(NullPointerException.class, () -> new ViewCourseEvalsInputData(null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ViewCourseEvalsInputData.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsCode() {
        assertTrue(new ViewCourseEvalsInputData("CSC207H1").toString().contains("CSC207H1"));
    }
}
package use_case.view_course_details;

import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewCourseDetailsInputDataTest {
    @Test
    void keepsCourseCode() {
        assertEquals("CSC207H1", new ViewCourseDetailsInputData("CSC207H1").getCourseCode());
    }

    @Test
    void rejectsNullCode() {
        assertThrows(NullPointerException.class, () -> new ViewCourseDetailsInputData(null));
    }

    @Test
    void equalsAndHashCode() {
        EqualsVerifier.forClass(ViewCourseDetailsInputData.class).suppress(Warning.NULL_FIELDS).verify();
    }

    @Test
    void toStringShowsCode() {
        assertTrue(new ViewCourseDetailsInputData("CSC207H1").toString().contains("CSC207H1"));
    }
}
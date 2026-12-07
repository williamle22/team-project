package use_case.view_course_evals;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class CourseEvalUnavailableExceptionTest {
    @Test
    void keepsMessageAndCause() {
        Throwable cause = new RuntimeException("disk");

        CourseEvalUnavailableException e = new CourseEvalUnavailableException("could not read", cause);

        assertEquals("could not read", e.getMessage());
        assertSame(cause, e.getCause());
    }
}
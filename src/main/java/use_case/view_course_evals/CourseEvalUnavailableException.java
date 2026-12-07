package use_case.view_course_evals;

/** Thrown by a {@link CourseEvalReader} when the evaluation source can't be read. */
public class CourseEvalUnavailableException extends RuntimeException {
    public CourseEvalUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
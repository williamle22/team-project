package use_case.view_course_evals;

import entity.course_eval.CourseEvals;

/** Read-only access to course evaluations. */
public interface CourseEvalReader {
    /**
     * Returns the course's evaluations, with no sections when it has none.
     *
     * @throws CourseEvalUnavailableException if the source can't be read
     */
    CourseEvals findEvals(String courseCode);
}
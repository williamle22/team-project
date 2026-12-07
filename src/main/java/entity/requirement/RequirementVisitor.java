package entity.requirement;

/** An operation over a requirement tree, with one method per node type. */
public interface RequirementVisitor<R> {
    /** Returns the result for an {@code and} node. */
    R visitAnd(AndReq node);

    /** Returns the result for an {@code or} node. */
    R visitOr(OrReq node);

    /** Returns the result for a {@code choose} node. */
    R visitChoose(ChooseReq node);

    /** Returns the result for a {@code not} node. */
    R visitNot(NotReq node);

    /** Returns the result for a {@code course} node. */
    R visitCourse(CourseReq node);

    /** Returns the result for a {@code credits} node. */
    R visitCredits(CreditsReq node);

    /** Returns the result for an {@code average} node. */
    R visitAverage(AverageReq node);

    /** Returns the result for a {@code gpa} node. */
    R visitGpa(GpaReq node);

    /** Returns the result for a {@code program} node. */
    R visitProgram(ProgramReq node);

    /** Returns the result for a {@code requirement} node, which references completion rows. */
    R visitRowRef(RowRefReq node);

    /** Returns the result for a {@code profile} node. */
    R visitProfile(ProfileReq node);

    /** Returns the result for a {@code text} node. */
    R visitText(TextReq node);
}

package use_case.check_graduation;

import entity.requirement.AndReq;
import entity.requirement.AverageReq;
import entity.requirement.ChooseReq;
import entity.requirement.CourseFilter;
import entity.requirement.CourseReq;
import entity.requirement.CreditsReq;
import entity.requirement.GpaReq;
import entity.requirement.NotReq;
import entity.requirement.OrReq;
import entity.requirement.ProfileReq;
import entity.requirement.ProgramReq;
import entity.requirement.Requirement;
import entity.requirement.RowRefReq;
import entity.requirement.TextKind;
import entity.requirement.TextReq;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlainRequirementPrinterTest {

    private static final PlainRequirementPrinter TEXT = new PlainRequirementPrinter();

    private static CourseReq course(String code) {
        return new CourseReq(code, null, false);
    }

    private static AndReq and(Requirement... items) {
        return new AndReq(List.of(items), null, false);
    }

    private static OrReq or(Requirement... items) {
        return new OrReq(List.of(items), false);
    }

    private static NotReq not(Requirement item) {
        return new NotReq(item, false);
    }

    private static RowRefReq row(Integer... rows) {
        return new RowRefReq(List.of(rows), false);
    }

    private static CreditsReq credits(double amount) {
        return new CreditsReq(amount, null, null, CourseFilter.any(), false);
    }

    private static CreditsReq credits(double amount, CourseFilter f) {
        return new CreditsReq(amount, null, null, f, false);
    }

    private static TextReq permission(String text) {
        return new TextReq(TextKind.PERMISSION, text, false);
    }

    private static TextReq other(String text) {
        return new TextReq(TextKind.OTHER, text, false);
    }

    private static ChooseReq choose(int count, Requirement... items) {
        return new ChooseReq(count, List.of(items), false);
    }

    @Test
    void printsCsMajorRow1() {
        OrReq r = or(credits(8.0),
                and(credits(7.5), not(course("CSC108H1"))),
                and(credits(7.5), course("CSC240H1"), not(course("CSC165H1"))),
                and(credits(7.0), not(course("CSC108H1")), course("CSC240H1"), not(course("CSC165H1"))),
                permission("(8.0 credits, including at least one 0.5 credit at the 400-level)"));
        assertEquals("8.0 credits or (7.5 credits, without CSC108H1) or (7.5 credits, CSC240H1, without CSC165H1)"
                + " or (7.0 credits, without CSC108H1, CSC240H1, without CSC165H1)", TEXT.print(r));
    }

    @Test
    void printsCsMajorRow3() {
        AndReq first = and(or(course("CSC108H1"), not(course("CSC108H1"))), course("CSC148H1"),
                or(course("CSC165H1"), course("CSC240H1")));
        AndReq calculus = and(or(course("MAT148H1"), course("MAT158H1"), course("MAT130H1"), course("MAT135H1")),
                or(course("MAT149H1"), course("MAT159H1"), course("MAT136H1")));
        AndReq r = and(or(first, and(course("CSC110Y1"), course("CSC111H1"))),
                or(calculus, course("MAT137Y1"), course("MAT157Y1")));
        assertEquals("(CSC108H1 (optional), CSC148H1, CSC165H1/CSC240H1) or (CSC110Y1, CSC111H1);"
                + " (MAT148H1/MAT158H1/MAT130H1/MAT135H1, MAT149H1/MAT159H1/MAT136H1) or MAT137Y1 or MAT157Y1",
                TEXT.print(r));
    }

    @Test
    void printsCsMajorRow4() {
        AndReq r = and(course("CSC207H1"), or(course("CSC236H1"), course("CSC240H1")), course("CSC258H1"),
                or(course("CSC263H1"), course("CSC265H1")),
                or(course("STA247H1"), course("STA237H1"), course("STA255H1"), course("STA257H1")));
        assertEquals("CSC207H1, CSC236H1/CSC240H1, CSC258H1, CSC263H1/CSC265H1, STA247H1/STA237H1/STA255H1/STA257H1",
                TEXT.print(r));
    }

    @Test
    void printsCsMajorRow15KeepingOtherText() {
        CourseFilter f = CourseFilter.builder().courses(List.of("CSC301H1", "CSC302H1")).build();
        OrReq r = or(credits(0.5, f), other("Students who complete the ASIP stream will also meet this requirement"));
        assertEquals("(0.5 credit from CSC301H1, CSC302H1) or Students who complete the ASIP stream will also meet"
                + " this requirement", TEXT.print(r));
    }

    @Test
    void printsHbaBreadthChoice() {
        OrReq r = or(choose(4, row(6), row(7), row(8), row(9), row(10)),
                and(choose(3, row(6), row(7), row(8), row(9), row(10)), row(11), row(12), row(13), row(14), row(15)));
        assertEquals("4 of Requirements 6-10 or (3 of Requirements 6-10, Requirements 11-15)", TEXT.print(r));
    }

    @Test
    void printsBreadthRow() {
        CourseFilter one = CourseFilter.builder().breadth(List.of(1)).build();
        CourseFilter two = CourseFilter.builder().breadth(List.of(1, 3)).build();
        assertEquals("1.0 credit in breadth 1 (Creative and Cultural Representations)", TEXT.print(credits(1.0, one)));
        assertEquals("0.5 credit in breadth 1/3", TEXT.print(credits(0.5, two)));
    }

    @Test
    void dropsPermissionTextOnlyBesideStructure() {
        assertEquals("0.5 credit", TEXT.print(or(credits(0.5), permission("including at least one 0.5 credit"))));
        assertEquals("Permission of the department or the instructor",
                TEXT.print(or(permission("Permission of the department"), permission("the instructor"))));
        assertEquals("CSC148H1 or Students in the ASIP stream", TEXT.print(or(course("CSC148H1"),
                other("Students in the ASIP stream"))));
    }

    @Test
    void joinsPlainCoursesWithSlashes() {
        assertEquals("CSC263H1/CSC265H1", TEXT.print(or(course("CSC263H1"), course("CSC265H1"))));
        assertEquals("CSC263H1 (min. 70%) or CSC265H1",
                TEXT.print(or(new CourseReq("CSC263H1", 70, false), course("CSC265H1"))));
        assertEquals("CSC263H1 (may be taken concurrently) or CSC265H1",
                TEXT.print(or(new CourseReq("CSC263H1", null, true), course("CSC265H1"))));
    }

    @Test
    void printsOptionalCourseOnlyForMatchingPair() {
        assertEquals("CSC108H1 (optional)", TEXT.print(or(course("CSC108H1"), not(course("CSC108H1")))));
        assertEquals("CSC108H1 or without CSC148H1", TEXT.print(or(course("CSC108H1"), not(course("CSC148H1")))));
    }

    @Test
    void flattensNestedOrsButNotConcurrentOnes() {
        assertEquals("CSC108H1/CSC148H1/CSC110Y1",
                TEXT.print(or(or(course("CSC108H1"), course("CSC148H1")), course("CSC110Y1"))));
        OrReq concurrent = new OrReq(List.of(course("CSC108H1"), course("CSC148H1")), true);
        assertEquals("CSC108H1/CSC148H1 (may be taken concurrently) or CSC110Y1",
                TEXT.print(or(concurrent, course("CSC110Y1"))));
    }

    @Test
    void flattensNestedAndsButNotConcurrentOnes() {
        assertEquals("CSC207H1, CSC209H1, CSC258H1",
                TEXT.print(and(course("CSC207H1"), and(course("CSC209H1"), course("CSC258H1")))));
        AndReq concurrent = new AndReq(List.of(course("CSC209H1"), course("CSC258H1")), null, true);
        assertEquals("CSC207H1; CSC209H1, CSC258H1 (may be taken concurrently)",
                TEXT.print(and(course("CSC207H1"), concurrent)));
    }

    @Test
    void separatesAndWithSemicolonsWhenItemsAreLists() {
        CourseFilter lists = CourseFilter.builder().lists(List.of("Group A", "Group B")).build();
        assertEquals("CSC207H1; 1.0 credit from Group A or Group B", TEXT.print(and(course("CSC207H1"),
                credits(1.0, lists))));
        CourseFilter courses = CourseFilter.builder().courses(List.of("CSC301H1", "CSC302H1")).build();
        assertEquals("CSC207H1; 1.0 credit from CSC301H1, CSC302H1", TEXT.print(and(course("CSC207H1"),
                credits(1.0, courses))));
    }

    @Test
    void groupsListsInsideChooseAndNot() {
        ChooseReq r = choose(2, course("CHM217H1"), or(and(course("CHM236H1"), course("CHM237H1")),
                course("CHM238Y1")), and(credits(0.5), course("CHM249H1")), or(course("CHM220H1"), course("CHM222H1")),
                and(course("CHM210H1"), credits(1.0, CourseFilter.builder().courses(List.of("A", "B")).build())));
        assertEquals("2 of: CHM217H1, ((CHM236H1, CHM237H1) or CHM238Y1), (0.5 credit, CHM249H1),"
                + " CHM220H1/CHM222H1, (CHM210H1; 1.0 credit from A, B)", TEXT.print(r));
        assertEquals("1 of: (Daniels students; see below)",
                TEXT.print(choose(1, other("Daniels students; see below"))));
        assertEquals("not (CSC108H1, CSC148H1)", TEXT.print(not(and(course("CSC108H1"), course("CSC148H1")))));
        assertEquals("not ANT204H1/ANT207H1", TEXT.print(not(or(course("ANT204H1"), course("ANT207H1")))));
    }

    @Test
    void printsRowReferences() {
        assertEquals("Requirement 6", TEXT.print(row(6)));
        assertEquals("Requirements 6 or 7", TEXT.print(row(6, 7)));
        assertEquals("Requirements 6, 7 or 9", TEXT.print(row(6, 7, 9)));
        assertEquals("Requirements 6, 8-10 or 12", TEXT.print(row(6, 8, 9, 10, 12)));
        assertEquals("Requirements 6-8", TEXT.print(row(6, 7, 8)));
        assertEquals("Requirements 5, 9 or 13", TEXT.print(or(row(5), row(9), row(13))));
        assertEquals("Requirement 11", TEXT.print(and(row(11))));
        assertEquals("Requirements 11-15", TEXT.print(and(row(11), row(12), row(13), row(14), row(15))));
        assertEquals("Requirements 11 and 12", TEXT.print(and(row(11), row(12))));
        assertEquals("2 of Requirements 6, 8-10", TEXT.print(choose(2, row(6), row(8), row(9), row(10))));
    }

    @Test
    void keepsMultiRowAndConcurrentReferencesSeparate() {
        assertEquals("Requirements 6 or 7; Requirement 9", TEXT.print(and(row(6, 7), row(9))));
        RowRefReq concurrent = new RowRefReq(List.of(9), true);
        assertEquals("Requirement 9 (may be taken concurrently), Requirement 6", TEXT.print(and(concurrent, row(6))));
        assertEquals("1 of: (Requirements 6 or 7), Requirement 9", TEXT.print(choose(1, row(6, 7), row(9))));
        assertEquals("Requirement 6 or CSC148H1", TEXT.print(or(row(6), course("CSC148H1"))));
    }

    @Test
    void printsEmptyGroups() {
        assertEquals("", TEXT.print(and()));
        assertEquals("", TEXT.print(or()));
        assertEquals("1 of: ", TEXT.print(new ChooseReq(1, List.of(), false)));
    }

    @Test
    void printsCredits() {
        assertEquals("0.5 credit", TEXT.print(credits(0.5)));
        assertEquals("1.0 credit", TEXT.print(credits(1.0)));
        assertEquals("1.5 credits", TEXT.print(credits(1.5)));
        CourseFilter levels = CourseFilter.builder().levels(List.of(300, 400)).transfer(true).build();
        assertEquals("at most 1.0 credit at the 300/400 level from transfer credits",
                TEXT.print(new CreditsReq(0, 1.0, null, levels, false)));
        CourseFilter same = CourseFilter.builder().perDesignator(true).build();
        assertEquals("at most 15.0 credits with the same designator",
                TEXT.print(new CreditsReq(0, 15.0, null, same, false)));
        CourseFilter hps = CourseFilter.builder().designators(List.of("HPS")).build();
        assertEquals("1.0 credit in HPS", TEXT.print(new CreditsReq(1.0, 2.0, null, hps, false)));
    }

    @Test
    void printsEveryFilterField() {
        CourseFilter f = CourseFilter.builder()
                .courses(List.of("HPS100H1", "HPS110H1"))
                .designators(List.of("HPS", "PHL"))
                .levels(List.of(300, 400))
                .breadth(List.of(4, 5))
                .lists(List.of("Group A", "Group B", "Group C"))
                .exclude(List.of("HPS390H1", "HPS391H1"))
                .excludeDesignators(List.of("RSM", "MGT"))
                .transfer(true)
                .minGrade(70)
                .build();
        assertEquals("2.0 credits from HPS100H1, HPS110H1 in HPS/PHL at the 300/400 level in breadth 4/5"
                        + " from Group A, Group B or Group C excluding HPS390H1, HPS391H1 outside RSM/MGT"
                        + " from transfer credits with at least 70%",
                TEXT.print(credits(2.0, f)));
    }

    @Test
    void printsAverage() {
        CourseFilter f = CourseFilter.builder().designators(List.of("ECO")).build();
        assertEquals("an average of at least 73% in ECO over 3.0 credits",
                TEXT.print(new AverageReq(73, 3.0, false, f, List.of(), false)));
        assertEquals("an average of at least 73% in ECO over 1.0 credit",
                TEXT.print(new AverageReq(73, 1.0, false, f, List.of(), false)));
        assertEquals("an average of at least 73% in ECO",
                TEXT.print(new AverageReq(73, null, false, f, List.of(), false)));
    }

    @Test
    void printsGpa() {
        assertEquals("a GPA of at least 3.00 (CHM credits)", TEXT.print(new GpaReq(3.0, "CHM credits", false)));
        assertEquals("a GPA of at least 1.85", TEXT.print(new GpaReq(1.85, null, false)));
    }

    @Test
    void printsTextOfProgramProfileAndText() {
        assertEquals("Drama Major, Specialist or Minor",
                TEXT.print(new ProgramReq(List.of("ASMAJ1645"), "Drama Major, Specialist or Minor", false)));
        assertEquals("Second year standing",
                TEXT.print(new ProfileReq("min_year_of_study", 2, "Second year standing", false)));
        assertEquals("Permission of the instructor", TEXT.print(permission("Permission of the instructor")));
    }

    @Test
    void printsCourses() {
        assertEquals("CSC148H1", TEXT.print(course("CSC148H1")));
        assertEquals("CSC148H1 (min. 70%)", TEXT.print(new CourseReq("CSC148H1", 70, false)));
        assertEquals("CSC148H1 (may be taken concurrently)", TEXT.print(new CourseReq("CSC148H1", null, true)));
    }
}

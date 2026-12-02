package use_case.view_course_details;

import entity.catalog.CatalogVersion;
import entity.catalog.Course;
import entity.catalog.Exclusions;
import entity.catalog.Program;
import entity.catalog.Requisite;
import entity.catalog.Section;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.CatalogReader;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static entity.catalog.BreadthCategory.LIVING_THINGS;
import static entity.catalog.BreadthCategory.PHYSICAL_MATHEMATICAL;
import entity.catalog.ExclusionItem;
import entity.requirement.TextKind;
import static testutil.CatalogFixtures.withExclusions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static testutil.CatalogFixtures.and;
import static testutil.CatalogFixtures.course;
import static testutil.CatalogFixtures.excludesCourses;
import static testutil.CatalogFixtures.or;
import static testutil.CatalogFixtures.req;
import static testutil.CatalogFixtures.withCoreq;
import static testutil.CatalogFixtures.withPrereq;
import static testutil.CatalogFixtures.withSessions;

class ViewCourseDetailsInteractorTest {
    private static final String CODE = "CSC207H1";

    private FakeCatalog catalog;
    private RecordingPresenter presenter;
    private ViewCourseDetailsInteractor interactor;

    @BeforeEach
    void setUp() {
        catalog = new FakeCatalog();
        presenter = new RecordingPresenter();
        interactor = new ViewCourseDetailsInteractor(catalog, presenter);
    }

    /** Adds the course to the catalog, requests it, and returns the output data. */
    private ViewCourseDetailsOutputData show(Course course) {
        catalog.courses.put(course.getCode(), course);
        interactor.execute(new ViewCourseDetailsInputData(course.getCode()));
        assertNull(presenter.failure);
        return presenter.success;
    }

    @Test
    void notLoadedFails() {
        catalog.loaded = false;

        interactor.execute(new ViewCourseDetailsInputData(CODE));

        assertEquals("Course data is still loading.", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void unknownCodeFails() {
        interactor.execute(new ViewCourseDetailsInputData("XYZ123H1"));

        assertEquals("XYZ123H1 isn't in the current calendar.", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void copiesBasicFields() {
        Course course = course(CODE, null, null, null, List.of(LIVING_THINGS, PHYSICAL_MATHEMATICAL), null);

        ViewCourseDetailsOutputData data = show(course);

        assertEquals(CODE, data.getCode());
        assertEquals(CODE + " title", data.getTitle());
        assertEquals("", data.getDescription());
        assertEquals(0.5, data.getWeight());
        assertEquals(List.of(
                        LIVING_THINGS.getDisplayName() + " (" + LIVING_THINGS.getNumber() + ")",
                        PHYSICAL_MATHEMATICAL.getDisplayName() + " (" + PHYSICAL_MATHEMATICAL.getNumber() + ")"),
                data.getBreadth());
    }

    @Test
    void sessionsBySection() {
        ViewCourseDetailsOutputData data = show(withSessions(CODE, List.of(Section.F, Section.S),
                List.of(Section.Y)));

        assertEquals(List.of("F", "S"), data.getFallWinterSections());
        assertEquals(List.of("Y"), data.getSummerSections());
    }

    @Test
    void notOfferedHasNoSessions() {
        ViewCourseDetailsOutputData data = show(course(CODE));

        assertEquals(List.of(), data.getFallWinterSections());
        assertEquals(List.of(), data.getSummerSections());
    }

    @Test
    void printsPrerequisiteTree() {
        ViewCourseDetailsOutputData data = show(withPrereq(CODE,
                and(req("CSC148H1", 60), or(req("MAT135H1"), req("MAT137Y1")))));

        assertEquals("(CSC148H1 (min. 60%) and (MAT135H1 or MAT137Y1))", data.getPrerequisites().getReadable());
        assertEquals("", data.getPrerequisites().getCalendarText());
        assertEquals(List.of(), data.getPrerequisites().getNotes());
    }

    @Test
    void printsCorequisiteTree() {
        ViewCourseDetailsOutputData data = show(withCoreq(CODE, req("MAT135H1")));

        assertEquals("MAT135H1", data.getCorequisites().getReadable());
        assertEquals(RequirementText.none(), data.getPrerequisites());
    }

    @Test
    void noRequisiteIsNone() {
        ViewCourseDetailsOutputData data = show(course(CODE));

        assertEquals(RequirementText.none(), data.getPrerequisites());
        assertEquals(RequirementText.none(), data.getCorequisites());
        assertEquals(RequirementText.none(), data.getExclusions());
    }

    @Test
    void unparsedRequisiteKeepsCalendarText() {
        Requisite unparsed = new Requisite(null, List.of("Check with the department."), "Permission of instructor");

        ViewCourseDetailsOutputData data = show(course(CODE, unparsed, null, null, List.of(), null));

        assertEquals(new RequirementText("", "Permission of instructor", List.of("Check with the department.")),
                data.getPrerequisites());
    }

    @Test
    void courseSetExclusionJoinsWithAnd() {
        Exclusions exclusions = new Exclusions(List.of(excludesCourses("CSC148H1", "CSC165H1")),
                List.of("An exclusion note."), "CSC148H1, CSC165H1");

        ViewCourseDetailsOutputData data = show(course(CODE, null, null, exclusions, List.of(), null));

        assertEquals(new RequirementText("CSC148H1 and CSC165H1", "CSC148H1, CSC165H1",
                List.of("An exclusion note.")), data.getExclusions());
    }

    @Test
    void severalExclusionItemsJoinWithSemicolon() {
        Exclusions exclusions = new Exclusions(
                List.of(excludesCourses("CSC148H1"), excludesCourses("MAT137Y1", "MAT157Y1")), List.of(), "");

        ViewCourseDetailsOutputData data = show(course(CODE, null, null, exclusions, List.of(), null));

        assertEquals("CSC148H1; MAT137Y1 and MAT157Y1", data.getExclusions().getReadable());
    }

    private String exclusionLine(ExclusionItem... items) {
        return show(withExclusions(CODE, items)).getExclusions().getReadable();
    }

    private static ExclusionItem filter(List<String> designators, List<Integer> levels, List<String> exclude,
                                        boolean concurrent, String note) {
        return new ExclusionItem(List.of(), designators, levels, exclude, concurrent, note, null, null);
    }

    @Test
    void textExclusionShowsItsText() {
        ExclusionItem text = new ExclusionItem(List.of(), List.of(), List.of(), List.of(), false, null,
                TextKind.OTHER, "Cannot be taken after any 300-level course");

        assertEquals("Cannot be taken after any 300-level course", exclusionLine(text));
    }

    @Test
    void filterWithLevelsAndExceptList() {
        ExclusionItem item = filter(List.of("CSC"), List.of(300, 400), List.of("CSC301H1", "CSC311H1"),
                false, null);

        assertEquals("any CSC course at the 300/400 level except CSC301H1, CSC311H1", exclusionLine(item));
    }

    @Test
    void filterWithoutLevelsOrExceptList() {
        ExclusionItem item = filter(List.of("CSC", "MAT"), List.of(), List.of(), false, null);

        assertEquals("any CSC/MAT course", exclusionLine(item));
    }

    @Test
    void concurrentCourseSetWithNote() {
        ExclusionItem item = new ExclusionItem(List.of("CSC148H1"), List.of(), List.of(), List.of(), true,
                "(or equivalent)", null, null);

        assertEquals("CSC148H1 (taken concurrently) (or equivalent)", exclusionLine(item));
    }

    @Test
    void concurrentFilterWithoutNote() {
        ExclusionItem item = filter(List.of("CSC"), List.of(), List.of(), true, null);

        assertEquals("any CSC course (taken concurrently)", exclusionLine(item));
    }

    @Test
    void mixedExclusionItemsAreJoined() {
        ExclusionItem courses = new ExclusionItem(List.of("CSC148H1", "CSC165H1"), List.of(), List.of(),
                List.of(), false, null, null, null);
        ExclusionItem filter = filter(List.of("CSC"), List.of(300, 400), List.of("CSC301H1"), false, null);

        assertEquals("CSC148H1 and CSC165H1; any CSC course at the 300/400 level except CSC301H1",
                exclusionLine(courses, filter));
    }

    private static final class RecordingPresenter implements ViewCourseDetailsOutputBoundary {
        ViewCourseDetailsOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(ViewCourseDetailsOutputData data) {
            success = data;
        }

        @Override
        public void prepareFailView(String message) {
            failure = message;
        }
    }

    private static final class FakeCatalog implements CatalogReader {
        boolean loaded = true;
        final Map<String, Course> courses = new HashMap<>();

        @Override
        public Optional<Course> findCourse(String code) {
            return Optional.ofNullable(courses.get(code));
        }

        @Override
        public Optional<Program> findProgram(String code) {
            return Optional.empty();
        }

        @Override
        public Collection<Course> allCourses() {
            return courses.values();
        }

        @Override
        public Collection<Program> allPrograms() {
            return List.of();
        }

        @Override
        public Optional<CatalogVersion> version() {
            return Optional.empty();
        }

        @Override
        public boolean isLoaded() {
            return loaded;
        }
    }
}
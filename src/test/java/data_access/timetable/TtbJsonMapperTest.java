package data_access.timetable;

import entity.catalog.Section;
import entity.term.Placement;
import entity.timetable.Activity;
import entity.timetable.ActivityType;
import entity.timetable.CourseOffering;
import entity.timetable.Location;
import entity.timetable.MeetingTime;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import testutil.JsonFixtures;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static entity.term.AcademicTerm.fall;
import static entity.term.AcademicTerm.summer;
import static entity.term.AcademicTerm.winter;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TtbJsonMapperTest {
    private static final String MAP = "https://map.utoronto.ca/?id=1809#!m/";
    private final TtbJsonMapper mapper = new TtbJsonMapper();

    private List<CourseOffering> fixture(String code) {
        return mapper.parse(JsonFixtures.read("ttb/" + code + ".json"));
    }

    private CourseOffering only(String code) {
        List<CourseOffering> offerings = fixture(code);
        assertEquals(1, offerings.size());
        return offerings.get(0);
    }

    private static String course(String session, String building) {
        return ("{'payload': {'pageableCourse': {'courses': [{'code': 'CSC148H1', 'sectionCode': 'F', "
                + "'sessions': ['" + session + "'], 'sections': [{'name': 'LEC0101', 'teachMethod': 'LEC', "
                + "'cancelInd': 'N', 'instructors': [], 'meetingTimes': [{'sessionCode': '" + session + "', "
                + "'start': {'day': 1, 'millisofday': 36000000}, 'end': {'day': 1, 'millisofday': 39600000}, "
                + "'building': " + building + "}]}]}]}}, 'status': [{'code': 0, 'message': 'Success'}]}")
                .replace('\'', '"');
    }

    private static String building(String code, String room, String suffix, String url) {
        return "{'buildingCode': '" + code + "', 'buildingRoomNumber': '" + room + "', 'buildingRoomSuffix': '"
                + suffix + "', 'buildingUrl': " + (url == null ? "null" : "'" + url + "'") + "}";
    }

    private Location onlyLocation(String json) {
        CourseOffering offering = mapper.parse(json).get(0);
        return offering.getActivities().get(0).getMeetings().get(0).getLocation().orElseThrow();
    }

    @Test
    void halfCourseHasFallAndWinterOfferings() {
        List<CourseOffering> offerings = fixture("CSC148H1");

        assertEquals(List.of(Placement.fallWinter(2026, Section.F), Placement.fallWinter(2026, Section.S)),
                offerings.stream().map(CourseOffering::getPlacement).collect(Collectors.toList()));
        assertEquals(12, offerings.get(0).getActivities().size());
        assertEquals(32, offerings.get(1).getActivities().size());
        assertEquals(Set.of(ActivityType.LEC, ActivityType.TUT), offerings.get(0).activityTypes());
    }

    @Test
    void fullYearMeetsInBothTerms() {
        CourseOffering ant100 = only("ANT100Y1");
        Location oi = new Location("OI", MAP + "494563");

        assertEquals(Placement.fallWinter(2026, Section.Y), ant100.getPlacement());
        assertEquals(List.of(
                new MeetingTime(fall(2026), DayOfWeek.THURSDAY, LocalTime.of(15, 0), LocalTime.of(17, 0), oi),
                new MeetingTime(winter(2027), DayOfWeek.THURSDAY, LocalTime.of(15, 0), LocalTime.of(17, 0), oi)),
                ant100.activity("LEC0101").orElseThrow().getMeetings());
    }

    @Test
    void fullCreditInOneTerm() {
        assertEquals(Placement.fallWinter(2026, Section.F), only("CSC110Y1").getPlacement());
    }

    @Test
    void practicalsParsed() {
        assertEquals(9, fixture("CHM135H1").get(0).activitiesOf(ActivityType.PRA).size());
    }

    @Test
    void asynchronousHasNoMeetings() {
        assertTrue(only("ANT100Y1").activity("LEC0201").orElseThrow().getMeetings().isEmpty());
    }

    @Test
    void cancelledSectionsSkipped() {
        CourseOffering ant100 = only("ANT100Y1");

        assertEquals(35, ant100.getActivities().size());
        assertTrue(ant100.activity("TUT1202").isEmpty());
        assertTrue(ant100.activity("TUT1602").isEmpty());
    }

    @Test
    void dayTimeAndLocation() {
        Activity lecture = fixture("CSC148H1").get(0).activity("LEC0101").orElseThrow();

        assertEquals(new Activity("LEC0101", ActivityType.LEC, List.of(
                new MeetingTime(fall(2026), DayOfWeek.WEDNESDAY, LocalTime.of(9, 0), LocalTime.of(11, 0),
                        new Location("MP", MAP + "494490")),
                new MeetingTime(fall(2026), DayOfWeek.MONDAY, LocalTime.of(10, 0), LocalTime.of(11, 0),
                        new Location("MS", MAP + "494491"))),
                List.of("Sadia Sharmin")), lecture);
    }

    @Test
    void noBuildingIsEmptyLocation() {
        MeetingTime practical = fixture("CHM135H1").get(0).activity("PRA0401").orElseThrow().getMeetings().get(0);

        assertTrue(practical.getLocation().isEmpty());
    }

    @Test
    void roomAndSuffixJoined() {
        assertEquals(new Location("BA 1130A", MAP + "1"),
                onlyLocation(course("20269", building("BA", "1130", "A", MAP + "1"))));
    }

    @Test
    void noRoomIsBuildingAlone() {
        assertEquals("BA", onlyLocation(course("20269", building("BA", "", "", MAP + "1"))).getName());
    }

    @Test
    void nullMapUrlIsEmpty() {
        assertTrue(onlyLocation(course("20269", building("BA", "1130", "", null))).getMapUrl().isEmpty());
    }

    @Test
    void instructorNamesJoined() {
        assertEquals(List.of("Katherine Patton", "Shawn Lehman", "Ivan Kalmar"),
                only("ANT100Y1").activity("LEC0101").orElseThrow().getInstructors());
    }

    @Test
    void summerSession() {
        CourseOffering offering = mapper.parse(course("20265", building("", "", "", null))).get(0);

        assertEquals(Placement.summer(2026, Section.F), offering.getPlacement());
        assertEquals(summer(2026), offering.getActivities().get(0).getMeetings().get(0).getTerm());
    }

    @Test
    void noResultsIsEmpty() {
        assertEquals(List.of(), fixture("ABC123H1"));
    }

    @Test
    void otherStatusThrows() {
        String body = "{\"payload\": null, \"status\": [{\"code\": 5000, \"message\": \"Server error\"}]}";

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> mapper.parse(body));
        assertEquals("EASI status 5000: Server error", e.getMessage());
    }

    @Test
    void unknownSessionMonthThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> mapper.parse(course("20263", building("", "", "", null))));
    }

    @Test
    void missingFieldThrows() {
        assertThrows(JSONException.class, () -> mapper.parse("{}"));
    }
}

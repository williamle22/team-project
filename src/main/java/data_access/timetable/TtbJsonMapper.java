package data_access.timetable;

import entity.catalog.Section;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.term.Season;
import entity.timetable.Activity;
import entity.timetable.ActivityType;
import entity.timetable.CourseOffering;
import entity.timetable.Location;
import entity.timetable.MeetingTime;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Converts Timetable Builder responses into {@link CourseOffering}s, and drops cancelled sections. A session code is
 * the year and a season digit: 9 for Fall, 1 for Winter, and 5 for Summer, so {@code 20269} is Fall 2026.
 */
public final class TtbJsonMapper {
    /**
     * Returns the offerings in a response body, or an empty list if EASI reports no matching course (status
     * {@code 4404}).
     *
     * @throws IllegalArgumentException if EASI reports any other error, or a session code has an unknown season digit
     * @throws org.json.JSONException if the body isn't in the expected format
     */
    public List<CourseOffering> parse(String responseBody) {
        JSONObject body = new JSONObject(responseBody);

        if (body.isNull("payload")) {
            JSONObject status = body.getJSONArray("status").getJSONObject(0);
            int code = status.getInt("code");

            if (code == 4404) {
                return List.of();
            }

            throw new IllegalArgumentException("EASI status " + code + ": " + status.getString("message"));
        }

        return objects(body.getJSONObject("payload").getJSONObject("pageableCourse").getJSONArray("courses"))
                .map(this::offering).collect(Collectors.toList());
    }

    private CourseOffering offering(JSONObject course) {
        return new CourseOffering(
                course.getString("code"),
                placement(course),
                objects(course.getJSONArray("sections"))
                        .filter(s -> "N".equals(s.getString("cancelInd")))
                        .map(this::activity).collect(Collectors.toList())
        );
    }

    private Placement placement(JSONObject course) {
        Section section = Section.fromString(course.getString("sectionCode"));
        AcademicTerm term = term(course.getJSONArray("sessions").getString(0));

        if (term.getSeason() == Season.SUMMER) {
            return Placement.summer(term.getYear(), section);
        } else if (term.getSeason() == Season.WINTER) {
            return Placement.fallWinter(term.getYear() - 1, section);
        }

        return Placement.fallWinter(term.getYear(), section);
    }

    private Activity activity(JSONObject section) {
        return new Activity(
                section.getString("name"),
                ActivityType.fromString(section.getString("teachMethod")),
                objects(section.getJSONArray("meetingTimes")).map(this::meeting).collect(Collectors.toList()),
                objects(section.getJSONArray("instructors")).map(this::instructor).collect(Collectors.toList())
        );
    }

    private MeetingTime meeting(JSONObject meetingTime) {
        return new MeetingTime(
                term(meetingTime.getString("sessionCode")),
                DayOfWeek.of(meetingTime.getJSONObject("start").getInt("day")),
                time(meetingTime.getJSONObject("start")),
                time(meetingTime.getJSONObject("end")),
                location(meetingTime.getJSONObject("building"))
        );
    }

    private Location location(JSONObject building) {
        String code = building.getString("buildingCode");

        if (code.isEmpty()) {
            return null;
        }

        return new Location(
                (code + " " + building.optString("buildingRoomNumber") + building.optString("buildingRoomSuffix"))
                        .strip(),
                building.optString("buildingUrl", null)
        );
    }

    private AcademicTerm term(String sessionCode) {
        int year = Integer.parseInt(sessionCode.substring(0, 4));

        switch (sessionCode.charAt(4)) {
            case '9':
                return AcademicTerm.fall(year);
            case '1':
                return AcademicTerm.winter(year);
            case '5':
                return AcademicTerm.summer(year);
            default:
                throw new IllegalArgumentException("unknown session code: " + sessionCode);
        }
    }

    private LocalTime time(JSONObject point) {
        return LocalTime.ofSecondOfDay(point.getInt("millisofday") / 1000);
    }

    private String instructor(JSONObject instructor) {
        return instructor.getString("firstName") + " " + instructor.getString("lastName");
    }

    private Stream<JSONObject> objects(JSONArray array) {
        return IntStream.range(0, array.length()).mapToObj(array::getJSONObject);
    }
}

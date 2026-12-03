package use_case.build_timetable;

import entity.timetable.CourseOffering;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

class FakeTimetableSource implements TimetableSource {
    final Map<String, List<CourseOffering>> offerings = new HashMap<>();
    final Set<String> failing = new HashSet<>();
    final List<String> requested = new ArrayList<>();

    @Override
    public TimetableFetch fetch(Collection<String> courseCodes) {
        requested.addAll(courseCodes);
        Map<String, List<CourseOffering>> found = new HashMap<>();
        Set<String> failed = new HashSet<>();
        for (String code : courseCodes) {
            if (failing.contains(code)) {
                failed.add(code);
            } else if (offerings.containsKey(code)) {
                found.put(code, offerings.get(code));
            }
        }
        return new TimetableFetch(found, failed);
    }
}

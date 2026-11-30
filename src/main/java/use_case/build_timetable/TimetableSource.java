package use_case.build_timetable;

import java.util.Collection;

public interface TimetableSource {
    TimetableFetch fetch(Collection<String> courseCodes);
}

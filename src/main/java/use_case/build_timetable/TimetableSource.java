package use_case.build_timetable;

import java.util.Collection;

/** Where Use Case 11 gets course sections and meeting times, such as the Timetable Builder. */
public interface TimetableSource {
    /**
     * Returns every offering of each code in {@code courseCodes}. A code that can't load goes in
     * {@link TimetableFetch#getFailedCodes()} instead of throwing.
     */
    TimetableFetch fetch(Collection<String> courseCodes);
}

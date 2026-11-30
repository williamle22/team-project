package use_case.build_timetable;

import entity.timetable.CourseOffering;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class TimetableFetch {
    private final Map<String, List<CourseOffering>> offerings;
    private final Set<String> failedCodes;

    public TimetableFetch(Map<String, List<CourseOffering>> offerings, Set<String> failedCodes) {
        Map<String, List<CourseOffering>> copy = new HashMap<>();
        Objects.requireNonNull(offerings, "offerings").forEach((code, list) -> copy.put(code, List.copyOf(list)));
        this.offerings = Map.copyOf(copy);
        this.failedCodes = Set.copyOf(Objects.requireNonNull(failedCodes, "failedCodes"));
    }

    public List<CourseOffering> offeringsFor(String code) {
        return offerings.getOrDefault(code, List.of());
    }

    public Set<String> getFailedCodes() {
        return failedCodes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TimetableFetch)) {
            return false;
        }
        TimetableFetch that = (TimetableFetch) o;
        return offerings.equals(that.offerings) && failedCodes.equals(that.failedCodes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(offerings, failedCodes);
    }

    @Override
    public String toString() {
        return "TimetableFetch{offerings=" + offerings + ", failedCodes=" + failedCodes + "}";
    }
}

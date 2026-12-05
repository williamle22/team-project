package entity.timetable;

import java.util.Objects;
import java.util.Optional;

/**
 * Where a meeting takes place: a building code and room, such as {@code BA 1130}, and a link to the building on the
 * campus map, if EASI gives one.
 */
public final class Location {
    private final String name;
    private final String mapUrl;

    /** Creates a location. {@code mapUrl} is {@code null} when EASI doesn't give a map link. */
    public Location(String name, String mapUrl) {
        this.name = Objects.requireNonNull(name, "name");
        this.mapUrl = mapUrl;
    }

    public String getName() {
        return name;
    }

    public Optional<String> getMapUrl() {
        return Optional.ofNullable(mapUrl);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Location)) {
            return false;
        }
        Location that = (Location) o;
        return name.equals(that.name) && Objects.equals(mapUrl, that.mapUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, mapUrl);
    }

    @Override
    public String toString() {
        return mapUrl == null ? name : name + " (" + mapUrl + ")";
    }
}

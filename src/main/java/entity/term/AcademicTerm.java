package entity.term;

import java.util.Objects;

/** A season in a calendar year. For example, Winter 2027 is January-April 2027. Terms sort in calendar order. */
public final class AcademicTerm implements Comparable<AcademicTerm> {
    private final Season season;
    private final int year;

    /** Creates a term. */
    public AcademicTerm(Season season, int year) {
        this.season = Objects.requireNonNull(season, "season");
        this.year = year;
    }

    /** Returns the Fall term of {@code year}. */
    public static AcademicTerm fall(int year) {
        return new AcademicTerm(Season.FALL, year);
    }

    /** Returns the Winter term of {@code year}. */
    public static AcademicTerm winter(int year) {
        return new AcademicTerm(Season.WINTER, year);
    }

    /** Returns the Summer term of {@code year}. */
    public static AcademicTerm summer(int year) {
        return new AcademicTerm(Season.SUMMER, year);
    }

    public Season getSeason() {
        return season;
    }

    public int getYear() {
        return year;
    }

    /** Returns the next term. For example, the term after Fall 2026 is Winter 2027. */
    public AcademicTerm next() {
        switch (season) {
            case WINTER:
                return summer(year);
            case SUMMER:
                return fall(year);
            default:
                return winter(year + 1);
        }
    }

    /** Returns the previous term. For example, the term before Winter 2027 is Fall 2026. */
    public AcademicTerm previous() {
        switch (season) {
            case FALL:
                return summer(year);
            case SUMMER:
                return winter(year);
            default:
                return fall(year - 1);
        }
    }

    /** Returns whether this term comes before {@code other} in calendar order. */
    public boolean isBefore(AcademicTerm other) {
        return compareTo(other) < 0;
    }

    /** Returns whether this term comes after {@code other} in calendar order. */
    public boolean isAfter(AcademicTerm other) {
        return compareTo(other) > 0;
    }

    @Override
    public int compareTo(AcademicTerm other) {
        if (year != other.year) {
            return Integer.compare(year, other.year);
        }
        return season.compareTo(other.season);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AcademicTerm)) {
            return false;
        }
        AcademicTerm that = (AcademicTerm) o;
        return season == that.season && year == that.year;
    }

    @Override
    public int hashCode() {
        return Objects.hash(season, year);
    }

    @Override
    public String toString() {
        String name = season.name();
        return name.charAt(0) + name.substring(1).toLowerCase() + " " + year;
    }
}

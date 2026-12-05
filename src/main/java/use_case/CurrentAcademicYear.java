package use_case;

import entity.term.Placement;
import entity.term.AcademicTerm;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Decides whether a placement is in the academic year that the current calendar covers. From May to August, that's the
 * current summer. Otherwise, it's the Fall-Winter year that started in the most recent September.
 */
public final class CurrentAcademicYear {
    private final Clock clock;

    /** Creates a check that reads today's date from {@code clock}. */
    public CurrentAcademicYear(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Returns whether {@code placement} is in the current academic year. */
    public boolean isCurrent(Placement placement) {
        LocalDate today = LocalDate.now(clock);
        int month = today.getMonthValue();

        if (month >= 5 && month <= 8) {
            return placement.isSummer() && placement.getYear() == today.getYear();
        }

        int academicYear = month >= 9 ? today.getYear() : today.getYear() - 1;

        return !placement.isSummer() && placement.academicYear() == academicYear;
    }

    // new method needed for use case interactor
    public AcademicTerm currentTerm() {
        LocalDate today = LocalDate.now(clock);
        int year = today.getYear();
        int month = today.getMonthValue();

        if (month >= 9) {
            return AcademicTerm.fall(year);
        }
        if (month >= 5) {
            return AcademicTerm.summer(year);
        }
        return AcademicTerm.winter(year);
    }
}

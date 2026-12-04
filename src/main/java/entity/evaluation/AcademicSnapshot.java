package entity.evaluation;

import entity.term.AcademicTerm;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

/**
 * What a student has done at one point in time, for checking requirements. {@code taken} holds courses finished before
 * that point, and {@code concurrent} holds courses taken at the same time. Both are keyed by course code, and a code is
 * never in both. Build one with {@link #builder()}.
 */
public final class AcademicSnapshot {
    private final Map<String, CourseRecord> taken;
    private final Map<String, CourseRecord> concurrent;
    private final Set<String> enrolledPrograms;
    private final Set<String> intendedPrograms;
    private final Double cgpa;
    private final Map<String, Object> profileFacts;
    private final AcademicTerm asOf;

    private AcademicSnapshot(Map<String, CourseRecord> taken, Map<String, CourseRecord> concurrent,
                             Set<String> enrolledPrograms, Set<String> intendedPrograms, Double cgpa,
                             Map<String, Object> profileFacts, AcademicTerm asOf) {
        this.taken = taken;
        this.concurrent = concurrent;
        this.enrolledPrograms = enrolledPrograms;
        this.intendedPrograms = intendedPrograms;
        this.cgpa = cgpa;
        this.profileFacts = profileFacts;
        this.asOf = asOf;
    }

    /** Returns a new, empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    public Map<String, CourseRecord> getTaken() {
        return taken;
    }

    public Map<String, CourseRecord> getConcurrent() {
        return concurrent;
    }

    public Set<String> getEnrolledPrograms() {
        return enrolledPrograms;
    }

    public Set<String> getIntendedPrograms() {
        return intendedPrograms;
    }

    public OptionalDouble getCgpa() {
        return cgpa == null ? OptionalDouble.empty() : OptionalDouble.of(cgpa);
    }

    /**
     * Returns the student's value for a profile attribute, such as {@code min_year_of_study}, or empty if it's unknown.
     */
    public Optional<Object> profileFact(String attr) {
        return Optional.ofNullable(profileFacts.get(attr));
    }

    /** Returns the term being checked, or empty if the snapshot covers the whole plan. */
    public Optional<AcademicTerm> getAsOf() {
        return Optional.ofNullable(asOf);
    }

    /** Returns the taken courses, then the concurrent ones. */
    public Collection<CourseRecord> allRecords() {
        Collection<CourseRecord> all = new ArrayList<>(taken.values());
        all.addAll(concurrent.values());

        return all;
    }

    /** Returns a copy that keeps only the courses in {@code codes}. Programs, CGPA, and profile facts stay the same. */
    public AcademicSnapshot restrictedTo(Set<String> codes) {
        Map<String, CourseRecord> takenCopy = new LinkedHashMap<>(taken);
        takenCopy.keySet().retainAll(codes);

        Map<String, CourseRecord> concurrentCopy = new LinkedHashMap<>(concurrent);
        concurrentCopy.keySet().retainAll(codes);

        return new AcademicSnapshot(Collections.unmodifiableMap(takenCopy), Collections.unmodifiableMap(concurrentCopy),
                enrolledPrograms, intendedPrograms, cgpa, profileFacts, asOf);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AcademicSnapshot)) {
            return false;
        }
        AcademicSnapshot that = (AcademicSnapshot) o;
        return taken.equals(that.taken)
                && concurrent.equals(that.concurrent)
                && enrolledPrograms.equals(that.enrolledPrograms)
                && intendedPrograms.equals(that.intendedPrograms)
                && Objects.equals(cgpa, that.cgpa)
                && profileFacts.equals(that.profileFacts)
                && Objects.equals(asOf, that.asOf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taken, concurrent, enrolledPrograms, intendedPrograms, cgpa, profileFacts, asOf);
    }

    @Override
    public String toString() {
        return "AcademicSnapshot{taken=" + taken.values() + ", concurrent=" + concurrent.values() + ", enrolled="
                + enrolledPrograms + ", intended=" + intendedPrograms + ", cgpa=" + cgpa + ", facts=" + profileFacts
                + ", asOf=" + asOf + "}";
    }

    /** Builds an {@code AcademicSnapshot}. A record replaces an earlier record with the same code. */
    public static final class Builder {
        private final Map<String, CourseRecord> taken = new LinkedHashMap<>();
        private final Map<String, CourseRecord> concurrent = new LinkedHashMap<>();
        private final Set<String> enrolledPrograms = new LinkedHashSet<>();
        private final Set<String> intendedPrograms = new LinkedHashSet<>();
        private final Map<String, Object> profileFacts = new LinkedHashMap<>();
        private Double cgpa;
        private AcademicTerm asOf;

        /** Adds {@code records} as courses finished before the snapshot's point in time. */
        public Builder taken(Collection<CourseRecord> records) {
            for (CourseRecord r : records) {
                taken.put(r.getCode(), r);
            }

            return this;
        }

        /** Adds {@code records} as courses finished before the snapshot's point in time. */
        public Builder taken(CourseRecord... records) {
            return taken(Arrays.asList(records));
        }

        /** Adds {@code records} as courses taken at the same time. */
        public Builder concurrent(Collection<CourseRecord> records) {
            for (CourseRecord r : records) {
                concurrent.put(r.getCode(), r);
            }

            return this;
        }

        /** Adds {@code records} as courses taken at the same time. */
        public Builder concurrent(CourseRecord... records) {
            return concurrent(Arrays.asList(records));
        }

        /** Adds a program the student is enrolled in. */
        public Builder enrolledProgram(String code) {
            enrolledPrograms.add(code);

            return this;
        }

        /** Adds a program the student intends to enrol in. */
        public Builder intendedProgram(String code) {
            intendedPrograms.add(code);

            return this;
        }

        /** Sets the student's CGPA. {@code null} means it's unknown. */
        public Builder cgpa(Double cgpa) {
            this.cgpa = cgpa;

            return this;
        }

        /** Sets the student's value for a profile attribute, such as {@code min_year_of_study}. */
        public Builder profileFact(String attr, Object value) {
            profileFacts.put(attr, value);

            return this;
        }

        /** Sets the term to check. {@code null} means no particular term. */
        public Builder asOf(AcademicTerm term) {
            this.asOf = term;

            return this;
        }

        /**
         * Builds the snapshot.
         *
         * @throws IllegalArgumentException if a code is both taken and concurrent
         */
        public AcademicSnapshot build() {
            for (String code : taken.keySet()) {
                if (concurrent.containsKey(code)) {
                    throw new IllegalArgumentException("in both taken and concurrent: " + code);
                }
            }

            return new AcademicSnapshot(
                    Collections.unmodifiableMap(new LinkedHashMap<>(taken)),
                    Collections.unmodifiableMap(new LinkedHashMap<>(concurrent)),
                    Collections.unmodifiableSet(new LinkedHashSet<>(enrolledPrograms)),
                    Collections.unmodifiableSet(new LinkedHashSet<>(intendedPrograms)),
                    cgpa,
                    Collections.unmodifiableMap(new LinkedHashMap<>(profileFacts)),
                    asOf);
        }
    }
}

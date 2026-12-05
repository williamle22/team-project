package app;

import entity.plan.Plan;
import entity.degree.DegreeType;
import entity.plan.ProgramStatus;
import entity.term.AcademicTerm;
import entity.term.Placement;
import entity.catalog.Section;
import use_case.PlanRepository;

import java.time.Year;
import java.util.Objects;

/** Temporary startup plan data until the home pane can load or create a plan. */
public final class TemporaryPlanStub {
    private TemporaryPlanStub() {}

    /** Creates and saves a four-year HBSc plan with a Computer Science major and sample CS courses. */
    public static Plan createAndSave(PlanRepository plans) {
        Objects.requireNonNull(plans, "plans");
        int fallYear = Year.now().getValue();
        Plan plan = Plan.create("My Plan");
        plan.setDegree(DegreeType.HBSC);
        plan.addProgram("ASMAJ1689", ProgramStatus.ENROLLED);
        for (int year = fallYear; year < fallYear + 4; year++) {
            plan.addTerm(AcademicTerm.fall(year));
            plan.addTerm(AcademicTerm.winter(year + 1));
        }

        addCourse(plan, "CSC108H1", fallYear, Section.F);
        addCourse(plan, "CSC165H1", fallYear, Section.F);
        addCourse(plan, "CSC148H1", fallYear, Section.S);
        addCourse(plan, "CSC207H1", fallYear + 1, Section.F);
        addCourse(plan, "CSC258H1", fallYear + 1, Section.F);
        addCourse(plan, "CSC236H1", fallYear + 1, Section.S);
        addCourse(plan, "CSC263H1", fallYear + 1, Section.S);
        addCourse(plan, "CSC209H1", fallYear + 2, Section.F);
        addCourse(plan, "CSC343H1", fallYear + 2, Section.F);
        addCourse(plan, "CSC369H1", fallYear + 2, Section.S);
        addCourse(plan, "CSC373H1", fallYear + 2, Section.S);
        addCourse(plan, "CSC301H1", fallYear + 3, Section.F);
        addCourse(plan, "CSC311H1", fallYear + 3, Section.F);
        addCourse(plan, "CSC384H1", fallYear + 3, Section.F);
        addCourse(plan, "CSC309H1", fallYear + 3, Section.S);
        addCourse(plan, "CSC443H1", fallYear + 3, Section.S);
        plans.save(plan);
        return plan;
    }

    private static void addCourse(Plan plan, String code, int fallYear, Section section) {
        plan.addCourse(code, Placement.fallWinter(fallYear, section));
    }
}

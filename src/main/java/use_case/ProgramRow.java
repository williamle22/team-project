package use_case;

import entity.catalog.Program;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Display-ready code and name for a program selected on a plan. */
public final class ProgramRow {
    private final String code;
    private final String name;
    private final ProgramStatus status;

    /** Creates a program row. */
    public ProgramRow(String code, String name, ProgramStatus status) {
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
        this.status = Objects.requireNonNull(status, "status");
    }

    /** Builds display rows from a plan. */
    public static List<ProgramRow> fromPlan(Plan plan, CatalogReader catalog) {
        return plan.getPrograms()
                .stream()
                .map(selection -> {
                    Program program = catalog.findProgram(selection.getCode()).orElse(null);
                    return new ProgramRow(selection.getCode(),
                            program == null ? selection.getCode() : program.getTitle(), selection.getStatus());
                })
                .collect(Collectors.toList());
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public ProgramStatus getStatus() {
        return status;
    }
}

package use_case;

import data_access.catalog.InMemoryCatalogRepository;
import entity.catalog.CatalogVersion;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static testutil.CatalogFixtures.program;
import static entity.catalog.ProgramType.SPECIALIST;

class ProgramRowTest {
    @Test void mapsCatalogTitlesAndFallsBackToCode() {
        Plan plan = Plan.restore(UUID.randomUUID(), "plan", null,
                List.of(new entity.plan.ProgramSelection("ASMAJ0101", ProgramStatus.ENROLLED),
                        new entity.plan.ProgramSelection("MISSING", ProgramStatus.INTENDED)),
                List.of(), List.of(), List.of());
        InMemoryCatalogRepository catalog = new InMemoryCatalogRepository(List.of(),
                List.of(program("ASMAJ0101", SPECIALIST, null)),
                new CatalogVersion("2026-2027", Instant.EPOCH));
        assertEquals(List.of("ASMAJ0101:ASMAJ0101 title:ENROLLED", "MISSING:MISSING:INTENDED"),
                ProgramRow.fromPlan(plan, catalog).stream().map(r -> r.getCode()+":"+r.getName()+":"+r.getStatus()).collect(Collectors.toList()));
    }
}

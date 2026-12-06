package use_case.remove_term_from_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RemoveTermInputDataTest {
    @Test
    void storesRequest() {
        UUID planId = UUID.randomUUID();
        RemoveTermInputData input = new RemoveTermInputData(planId, Season.SUMMER.name(), 2027);
        assertEquals(planId, input.getPlanId());
        assertEquals(Season.SUMMER.name(), input.getSeason());
        assertEquals(2027, input.getYear());
    }

    @Test
    void rejectsInvalidValues() {
        UUID planId = UUID.randomUUID();
        assertThrows(NullPointerException.class, () -> new RemoveTermInputData(null, Season.FALL.name(), 2027));
        assertThrows(NullPointerException.class, () -> new RemoveTermInputData(planId, null, 2027));
        assertThrows(IllegalArgumentException.class, () -> new RemoveTermInputData(planId, Season.FALL.name(), 0));
    }
}

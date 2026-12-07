package use_case.add_term_to_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AddTermToPlanInputDataTest {
    private static final UUID PLAN_ID = UUID.randomUUID();

    @Test
    void storesPlanSeasonAndYear() {
        AddTermToPlanInputData input = new AddTermToPlanInputData(PLAN_ID, Season.SUMMER.name(), 2027);
        assertEquals(PLAN_ID, input.getPlanId());
        assertEquals(Season.SUMMER.name(), input.getSeason());
        assertEquals(2027, input.getYear());
    }

    @Test
    void validatesRequiredValues() {
        assertThrows(NullPointerException.class, () -> new AddTermToPlanInputData(null, Season.FALL.name(), 2027));
        assertThrows(NullPointerException.class, () -> new AddTermToPlanInputData(PLAN_ID, null, 2027));
        assertThrows(IllegalArgumentException.class, () -> new AddTermToPlanInputData(PLAN_ID, Season.FALL.name(), 0));
    }

    @Test
    void equalityAndStringIncludeTerm() {
        AddTermToPlanInputData input = new AddTermToPlanInputData(PLAN_ID, Season.SUMMER.name(), 2027);
        AddTermToPlanInputData same = new AddTermToPlanInputData(PLAN_ID, Season.SUMMER.name(), 2027);
        assertEquals(input, input);
        assertEquals(input, same);
        assertEquals(input.hashCode(), same.hashCode());
        assertNotEquals(input, null);
        assertNotEquals(input, "not an input");
        assertNotEquals(input, new AddTermToPlanInputData(UUID.randomUUID(), Season.SUMMER.name(), 2027));
        assertNotEquals(input, new AddTermToPlanInputData(PLAN_ID, Season.FALL.name(), 2027));
        assertNotEquals(input, new AddTermToPlanInputData(PLAN_ID, Season.SUMMER.name(), 2028));
        assertTrue(input.toString().contains("SUMMER 2027"));
    }
}

package use_case.add_term_to_plan;

import entity.term.Season;
import org.junit.jupiter.api.Test;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AddTermToPlanInputDataTest {
    private static final UUID PLAN_ID = UUID.randomUUID();

    @Test
    void storesPlanSeasonAndYear() {
        AddTermToPlanInputData input = new AddTermToPlanInputData(PLAN_ID, Season.SUMMER, 2027);
        assertEquals(PLAN_ID, input.getPlanId());
        assertEquals(Season.SUMMER, input.getSeason());
        assertEquals(2027, input.getYear());
    }

    @Test
    void validatesRequiredValues() {
        assertThrows(NullPointerException.class, () -> new AddTermToPlanInputData(null, Season.FALL, 2027));
        assertThrows(NullPointerException.class, () -> new AddTermToPlanInputData(PLAN_ID, null, 2027));
        assertThrows(IllegalArgumentException.class, () -> new AddTermToPlanInputData(PLAN_ID, Season.FALL, 0));
    }

    @Test
    void equalityAndStringIncludeTerm() {
        AddTermToPlanInputData input = new AddTermToPlanInputData(PLAN_ID, Season.SUMMER, 2027);
        assertEquals(input, new AddTermToPlanInputData(PLAN_ID, Season.SUMMER, 2027));
        assertNotEquals(input, new AddTermToPlanInputData(PLAN_ID, Season.FALL, 2027));
        assertTrue(input.toString().contains("Summer 2027"));
    }
}

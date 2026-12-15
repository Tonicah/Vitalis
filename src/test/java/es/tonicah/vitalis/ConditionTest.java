package es.tonicah.vitalis;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConditionTest {
    @Test void progression() {
        int[] duration = new int[3];
        for (int ticks=Condition.DURATION; ticks>0; ticks--) {
            duration[Condition.phase(ticks).ordinal()]++;
        }
        assertArrayEquals(new int[]{900,1200,600},duration);
        assertEquals(Condition.Phase.EARLY, Condition.phase(1801));
        assertEquals(Condition.Phase.PEAK, Condition.phase(1800));
        assertEquals(Condition.Phase.RECOVERY, Condition.phase(600));
        assertNull(Condition.phase(0));
        assertNull(Condition.phase(-1));
        assertNull(Condition.phase(2701));
    }

    @Test void savedCases() {
        for (Condition c : Condition.values()) assertSame(c,Condition.fromId(c.id));
        assertNull(Condition.fromId("unknown"));
    }
}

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
    @Test void criticalWindowAndSafetySwitch() {
        assertEquals(26,Condition.values().length);
        for(Condition c:Condition.values()) for(int roll:new int[]{0,19,20,49,50,64,65,74,75,89,90,99}) {
            int pulses=0;
            for(int t=2700;t>0;t--) {
                assertFalse(c.damagePulse(t,roll,false));
                assertTrue(c.factor(t,roll)>=0 && c.factor(t,roll)<=6);
                if(c.damagePulse(t,roll,true)) {
                    assertEquals(5,c.severity(t,roll));
                    assertTrue(t<=800 && t>600);
                    pulses++;
                }
            }
            assertEquals(c.critical(900,roll)?5:0,pulses);
        }
        assertFalse(Condition.COLD.critical(800,99));
        assertTrue(Condition.PLAGUE.critical(800,0));
        assertFalse(Condition.COVID.critical(800,0));
        assertTrue(Condition.COVID.complication(75));
        assertTrue(Condition.FLU1918.complication(50));
    }
}

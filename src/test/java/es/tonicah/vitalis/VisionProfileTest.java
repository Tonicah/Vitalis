package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class VisionProfileTest {
    @Test
    void selectsSymptomsAndGradesVisibility() {
        assertEquals(new VisionProfile(4, 0, 0, 0), VisionProfile.forCase(Condition.FLU, 1, 4));
        assertEquals(new VisionProfile(0, 2, 0, 0), VisionProfile.forCase(Condition.CONJUNCTIVITIS, .5, 2));
        assertEquals(new VisionProfile(4, 0, 25, 0), VisionProfile.forCase(Condition.PLAGUE, 1, 2));
        assertEquals(new VisionProfile(4, 0, 40, 4), VisionProfile.forCase(Condition.MALARIA, 1, 4));
        assertEquals(new VisionProfile(4, 0, 90, 0), VisionProfile.forCase(Condition.PLAGUE, 1, 5));
        assertEquals(VisionProfile.CLEAR, VisionProfile.forCase(Condition.FLU, 0, 1));
    }

    @Test
    void combinesConcurrentSymptomsWithoutStackingAndEncodesAllFour() {
        var combined = new VisionProfile(1, 3, 0, 4).combine(new VisionProfile(4, 0, 70, 2))
                .combine(new VisionProfile(4, 0, 0, 0));
        assertEquals(new VisionProfile(4, 3, 70, 4), combined);
        assertEquals(combined, VisionProfile.unpack(combined.packed()));
        assertEquals(VisionProfile.CLEAR, VisionProfile.unpack(0));
    }
    @Test void silentGradesAndOtitis() {
        for (Condition condition : Condition.values()) {
            assertEquals(VisionProfile.CLEAR, VisionProfile.forCase(condition, 1, 0));
        }
        assertEquals(new VisionProfile(0, 0, 0, 3), VisionProfile.forCase(Condition.OTITIS, 1, 3));
    }
}

package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class VisionProfileTest {
    @Test
    void selectsSymptomsAndKeepsDarknessForCriticalPlague() {
        assertEquals(new VisionProfile(4, 0, 0), VisionProfile.forCase(Condition.FLU, 1, false));
        assertEquals(new VisionProfile(0, 2, 0), VisionProfile.forCase(Condition.CONJUNCTIVITIS, .5, false));
        assertEquals(VisionProfile.CLEAR, VisionProfile.forCase(Condition.PLAGUE, 1, false));
        assertEquals(VisionProfile.CLEAR, VisionProfile.forCase(Condition.MALARIA, 1, true));
        assertEquals(new VisionProfile(0, 0, 4), VisionProfile.forCase(Condition.PLAGUE, 1, true));
        assertEquals(VisionProfile.CLEAR, VisionProfile.forCase(Condition.FLU, 0, false));
    }

    @Test
    void combinesConcurrentSymptomsWithoutStackingAndEncodesAllThree() {
        var combined = new VisionProfile(1, 3, 0).combine(new VisionProfile(4, 0, 2))
                .combine(new VisionProfile(4, 0, 0));
        assertEquals(new VisionProfile(4, 3, 2), combined);
        assertEquals(combined, VisionProfile.unpack(combined.packed()));
        assertEquals(VisionProfile.CLEAR, VisionProfile.unpack(0));
    }
}

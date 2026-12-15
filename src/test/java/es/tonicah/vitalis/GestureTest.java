package es.tonicah.vitalis;

import java.util.EnumSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GestureTest {
    @Test void onlyApprovedCuesAnimate() {
        var seen = EnumSet.noneOf(Gesture.class);
        for (Condition c : Condition.values()) {
            for (Symptom cue : Symptom.profile(c)) {
                var gesture = Gesture.forCue(c, cue);
                seen.add(gesture);
                if (cue == Symptom.COUGH || cue == Symptom.DEEP_COUGH)
                    assertEquals(Gesture.COUGH, gesture);
                else if (cue == Symptom.SHIVER)
                    assertEquals(Gesture.SHIVER, gesture);
                else if (cue == Symptom.STOMACH || (cue == Symptom.GASP && c.signal == Condition.Signal.PAIN))
                    assertEquals(Gesture.ABDOMEN, gesture);
                else assertEquals(Gesture.NONE, gesture);
            }
        }
        assertEquals(EnumSet.allOf(Gesture.class), seen);
    }

    @Test void posesEaseInAndReturnToVanilla() {
        for (Gesture gesture : Gesture.values()) {
            assertEquals(0f, gesture.weight(-1));
            assertEquals(0f, gesture.weight(0));
            assertEquals(0f, gesture.weight(gesture.ticks));
            assertEquals(0f, gesture.weight(gesture.ticks + 1));
            if (gesture == Gesture.NONE) continue;
            assertEquals(1f, gesture.weight(gesture.ticks * .5f));
            for (float t = 0; t < gesture.ticks; t += .25f) {
                float w = gesture.weight(t);
                assertTrue(w >= 0 && w <= 1);
            }
        }
    }
}

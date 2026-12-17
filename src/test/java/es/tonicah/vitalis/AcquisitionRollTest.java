package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AcquisitionRollTest {
    @Test
    void keepsTheNoCaseOutcomeAndNormalizesOverflow() {
        assertEquals(0, AcquisitionRoll.choose(.01, new double[]{.02, .03}));
        assertEquals(1, AcquisitionRoll.choose(.04, new double[]{.02, .03}));
        assertEquals(-1, AcquisitionRoll.choose(.05, new double[]{.02, .03}));
        assertEquals(0, AcquisitionRoll.choose(.49, new double[]{.8, .8}));
        assertEquals(1, AcquisitionRoll.choose(.51, new double[]{.8, .8}));
        assertEquals(-1, AcquisitionRoll.choose(0, new double[]{0, 0}));
    }

    @Test
    void preventionUsesTheOriginalDrawWithoutShiftingOtherOutcomes() {
        double[] baseline = {.20, .10};
        double[] reduced = {.10, .10};
        assertEquals(new AcquisitionRoll.Outcome(0, false), AcquisitionRoll.protectedOutcome(.08, baseline, reduced));
        assertEquals(new AcquisitionRoll.Outcome(0, true), AcquisitionRoll.protectedOutcome(.15, baseline, reduced));
        assertEquals(new AcquisitionRoll.Outcome(1, false), AcquisitionRoll.protectedOutcome(.25, baseline, reduced));
        assertEquals(new AcquisitionRoll.Outcome(-1, false), AcquisitionRoll.protectedOutcome(.75, baseline, reduced));
    }

    @Test
    void densityActivityAndDepthUseInclusiveBoundaries() {
        for (int i = 0; i < 7; i++) {
            assertEquals(i, AcquisitionRoll.density(new int[]{1, 2, 6, 11, 21, 31, 51}[i]));
            assertEquals(i, AcquisitionRoll.density(new int[]{1, 5, 10, 20, 30, 50, 1000}[i]));
        }
        assertEquals(0, AcquisitionRoll.activity(0));
        assertEquals(1, AcquisitionRoll.activity(20));
        assertEquals(2, AcquisitionRoll.activity(21));
        assertEquals(2, AcquisitionRoll.activity(60));
        assertEquals(3, AcquisitionRoll.activity(61));
        assertEquals(0, AcquisitionRoll.depth(33));
        assertEquals(1, AcquisitionRoll.depth(32));
        assertEquals(1, AcquisitionRoll.depth(1));
        assertEquals(2, AcquisitionRoll.depth(0));
        assertEquals(2, AcquisitionRoll.depth(-31));
        assertEquals(3, AcquisitionRoll.depth(-32));
        assertEquals(3, AcquisitionRoll.depth(-47));
        assertEquals(4, AcquisitionRoll.depth(-48));
    }

    @Test
    void bundledRulesCoverAllConditionsAndRejectInvalidProbabilities() throws IOException {
        var rules = AcquisitionRules.defaults();
        assertEquals(23, rules.diseases().size());
        assertEquals(.00027, rules.diseases().values().stream()
                .mapToDouble(AcquisitionRules.Disease::spontaneous).sum(), 1e-10);
        assertEquals(.000222, Condition.CATALOG.stream().map(rules::disease)
                .mapToDouble(AcquisitionRules.Disease::spontaneous).sum(), 1e-10);
        assertEquals(21600, rules.disease(Condition.CHICKENPOX).immunity());
        var invalidFood = new ArrayList<>(rules.food());
        invalidFood.add(new AcquisitionRules.Food(List.of("minecraft:carrot"), 1.01, false));
        var invalid = new AcquisitionRules(rules.diseases(), rules.mobs(), rules.environment(), invalidFood,
                rules.gear(), rules.miningBlocks(), rules.rarity(), rules.foodCategories());
        assertThrows(IllegalArgumentException.class, invalid::validated);
    }
    @Test void exactCutsAndZeroWeightsPreserveBothVectors() {
        double[] weights = {0, 1, 1};
        double[] protectedWeights = {0, .5, 1};
        assertEquals(new AcquisitionRoll.Outcome(1, false),
                AcquisitionRoll.protectedOutcome(Math.nextDown(.25), weights, protectedWeights));
        assertEquals(new AcquisitionRoll.Outcome(1, true),
                AcquisitionRoll.protectedOutcome(.25, weights, protectedWeights));
        assertEquals(new AcquisitionRoll.Outcome(2, false),
                AcquisitionRoll.protectedOutcome(.5, weights, protectedWeights));
        org.junit.jupiter.api.Assertions.assertArrayEquals(new double[]{0, 1, 1}, weights);
        org.junit.jupiter.api.Assertions.assertArrayEquals(new double[]{0, .5, 1}, protectedWeights);
    }
}

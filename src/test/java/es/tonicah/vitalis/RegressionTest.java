package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.fml.config.VitalisTestConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RegressionTest {
    private final CompoundTag data = new CompoundTag();
    private AcquisitionRules rules;

    @BeforeEach void defaults() throws Exception {
        rules = AcquisitionRules.defaults();
        for (String key : List.of("cases", "immunity", "history", "relapses")) data.put(key, new CompoundTag());
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "enableNaturalAcquisition", false);
    }

    @AfterEach void unload() {
        AcquisitionConfig.SPEC.acceptConfig(null);
    }

    private CompoundTag incubating(Condition condition, boolean food) {
        var state = new CompoundTag();
        state.putBoolean("food", food);
        state.putLong("onset", 2);
        state.putLong("acute", 3);
        state.putLong("recover", 5);
        state.putLong("end", 6);
        state.putInt("severity", 2);
        state.putBoolean("priorHistory", false);
        data.getCompound("history").putBoolean(condition.id, true);
        data.getCompound("cases").put(condition.id, state);
        return state;
    }

    @Test void miningSurvivesFullSlotAndExpiresIndividually() {
        incubating(Condition.COLD, false);
        assertFalse(NaturalCases.hasSpace(data, false));
        for (int i = 0; i < 62; i++) {
            data.putLong("age", i);
            MiningWindow.record(data);
        }
        assertEquals(61, MiningWindow.count(data));
        var saved = data.copy();
        saved.putLong("age", 120);
        assertEquals(61, MiningWindow.count(saved));
        assertEquals(1, MiningWindow.nextExpiry(saved));
        saved.putLong("age", 121);
        assertEquals(60, MiningWindow.count(saved));
        saved.putLong("age", 181);
        assertEquals(0, MiningWindow.count(saved));
        assertEquals(0, MiningWindow.nextExpiry(saved));
    }

    @Test void slotsAndCancellationRestoreEligibilityWithoutProtection() {
        incubating(Condition.COLD, false);
        assertFalse(NaturalCases.eligible(data, Condition.COLD, true));
        assertTrue(NaturalCases.eligible(data, Condition.GASTROENTERITIS, true));
        incubating(Condition.GASTROENTERITIS, true);
        assertFalse(NaturalCases.hasSpace(data, true));
        NaturalCases.cancel(data);
        assertTrue(NaturalCases.eligible(data, Condition.COLD, false));
        assertTrue(NaturalCases.hasSpace(data, true));
        assertTrue(data.getCompound("history").isEmpty());
        assertTrue(data.getCompound("immunity").isEmpty());
        assertFalse(data.contains("protectedUntil"));
    }

    @Test void progressionAndRecoveryUseIndependentDeadlines() {
        var state = incubating(Condition.COLD, false);
        NaturalCases.applyComplication(state, Condition.COLD, Condition.OTITIS, true);
        assertTrue(NaturalCases.advance(null, data, rules).isEmpty());
        assertEquals(2000, NaturalCases.advance(null, data, rules).getFirst().phaseTicks());
        var active = NaturalCases.advance(null, data, rules);
        assertEquals(2, active.size());
        assertEquals(1000, active.getFirst().phaseTicks());
        assertEquals(Condition.OTITIS, active.getLast().condition());
        assertEquals(1, NaturalCases.count(data, false));
        assertFalse(NaturalCases.eligible(data, Condition.OTITIS, true));
        var saved = data.copy();
        assertEquals(2, NaturalCases.advance(null, saved, rules).size());
        var recovery = NaturalCases.advance(null, saved, rules);
        assertEquals(1, recovery.size());
        assertEquals(400, recovery.getFirst().phaseTicks());
        assertTrue(NaturalCases.advance(null, saved, rules).isEmpty());
        assertEquals(306, saved.getLong("protectedUntil"));
        assertEquals(1806, saved.getCompound("immunity").getLong("cold"));
        saved.putLong("age", 306);
        assertTrue(NaturalCases.eligible(saved, Condition.FLU, false));
        assertFalse(NaturalCases.eligible(saved, Condition.COLD, false));
        saved.putLong("age", 1806);
        assertTrue(NaturalCases.eligible(saved, Condition.COLD, false));
    }

    @Test void silentCaseMakesOnlyOneDecision() {
        var state = incubating(Condition.COLD, false);
        state.putInt("severity", 0);
        data.putLong("age", 2);
        assertTrue(NaturalCases.advance(null, data, rules).isEmpty());
        assertTrue(state.getBoolean("rolledComplication"));
        state.putInt("severity", 2);
        assertEquals(1, NaturalCases.advance(null, data, rules).size());
        assertFalse(state.contains("complication"));
    }

    @Test void complicationsFilterTargetsAndDrawOnce() {
        var state = incubating(Condition.COLD, false);
        incubating(Condition.OTITIS, true);
        var calls = new AtomicInteger();
        var rule = rules.disease(Condition.COLD);
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "enableComplications", false);
        NaturalCases.rollComplication(() -> fail(), data, state, Condition.COLD, rule, null, rules);
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "complicationMultiplier", 0.0);
        NaturalCases.rollComplication(() -> fail(), data, state, Condition.COLD, rule, null, rules);
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "complicationMultiplier", 2.0);
        NaturalCases.rollComplication(() -> {
            calls.incrementAndGet();
            return .15;
        }, data, state, Condition.COLD, rule, null, rules);
        assertEquals(1, calls.get());
        assertEquals("sinusitis", state.getString("complication"));
        assertEquals(.08, rule.complications().get("sinusitis"));
        assertEquals(.04, rule.complications().get("otitis"));
    }

    @Test void onlyPreventedCandidateContributesToWear() {
        var mask = new Exposure.Protection(null, null, .5);
        var suit = new Exposure.Protection(null, null, .8);
        var gear = java.util.Map.of(Condition.COLD, List.of(mask), Condition.MALARIA, List.of(suit));
        var weights = new double[Condition.values().length];
        weights[Condition.COLD.ordinal()] = .2;
        var reduced = weights.clone();
        reduced[Condition.COLD.ordinal()] = .1;
        assertTrue(Exposure.wearTargets(AcquisitionRoll.protectedOutcome(.01, weights, reduced), gear).isEmpty());
        assertTrue(Exposure.wearTargets(AcquisitionRoll.protectedOutcome(.9, weights, reduced), gear).isEmpty());
        assertEquals(List.of(mask), Exposure.wearTargets(AcquisitionRoll.protectedOutcome(.15, weights, reduced), gear));
    }

    @Test void disabledRoutesSkipBeforeWorldAccess() {
        var exposure = new Exposure(rules, null, new Clothing(95, java.util.Map.of(), java.util.Map.of(), rules.gear()));
        var session = new DebugMonitor.Session();
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "spontaneous", false);
        session.begin(label("spontaneous"));
        exposure.spontaneous(null, data, session);
        assertTrue(session.records().contains(label("reason") + ": " + label("disabled")));
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "proximityRadius", 0.0);
        session.begin(label("nearby"));
        exposure.proximity(null, data, session);
        assertTrue(session.records().contains(label("reason") + ": " + label("radius_zero")));
        assertTrue(session.records().contains("# " + label("roll") + "\n" + label("na")));
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "acquisitionMultiplier", 0.0);
        session.begin(label("spontaneous"));
        exposure.spontaneous(null, data, session);
        assertTrue(session.records().contains(label("reason") + ": " + label("zero")));
    }

    @Test void equipmentCoverageAndMultiplication() {
        var gear = rules.gear();
        var route = AcquisitionRules.Route.ENVIRONMENT;
        var trigger = AcquisitionRules.Trigger.RAIN;
        var suit = gear.stream().filter(g -> g.items().getFirst().startsWith("vitalis:bio_"))
                .filter(g -> g.covers(route, trigger, false))
                .map(g -> new Exposure.Protection(null, null, g.reduction())).toList();
        assertEquals(3, suit.size());
        assertEquals(.05, Exposure.protectedRisk(1, suit), 1e-12);
        var masks = gear.stream().filter(g -> g.items().getFirst().endsWith("_mask")).toList();
        assertEquals(4, masks.size());
        for (var mask : masks) {
            assertFalse(mask.covers(route, trigger, rules.disease(Condition.MALARIA).respiratory()));
            assertTrue(mask.covers(route, trigger, rules.disease(Condition.COLD).respiratory()));
            assertFalse(mask.covers(AcquisitionRules.Route.FOOD, null, true));
            var worn = new java.util.ArrayList<>(suit);
            worn.add(new Exposure.Protection(null, null, mask.reduction()));
            assertEquals(mask.items().getFirst().contains("basic") ? .0005625 : .00016875,
                    Exposure.protectedRisk(.0225, worn), 1e-12);
        }
    }
}

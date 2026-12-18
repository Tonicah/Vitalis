package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.neoforged.fml.config.VitalisTestConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BalanceTest {
    private final CompoundTag data = new CompoundTag();
    private final RandomSource random = RandomSource.create(123);
    private AcquisitionRules rules;

    @BeforeEach void setup() throws Exception {
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "enableNaturalAcquisition", false);
        rules = AcquisitionRules.defaults();
        for (String key : List.of("cases", "history", "immunity", "relapses")) data.put(key, new CompoundTag());
    }

    @AfterEach void unload() {
        AcquisitionConfig.SPEC.acceptConfig(null);
    }

    private String legacy() throws Exception {
        try (var stream = getClass().getResourceAsStream("/migration/pre-balance.json")) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test void catalogAndDevelopmentAccessAreSeparate() {
        var primary = Set.of("cold", "flu", "bronchitis", "pneumonia", "asthma", "migraine", "gastroenteritis",
                "chickenpox", "malaria", "plague", "sculk", "end", "swamp");
        var reserved = Set.of("anemia", "gout", "appendicitis", "stones", "hypothyroidism", "arthritis", "shingles", "meniere");
        assertEquals(primary, Condition.CATALOG.stream().map(c -> c.id).collect(java.util.stream.Collectors.toSet()));
        for (var c : Condition.values()) {
            assertEquals(reserved.contains(c.id), c.reserved());
            assertEquals(primary.contains(c.id), NaturalCases.eligible(data, c, false));
            assertEquals(Set.of("otitis", "sinusitis").contains(c.id), !c.primary() && !c.reserved());
        }
        assertEquals(Set.of("otitis", "sinusitis"), rules.disease(Condition.COLD).complications().keySet());
        assertTrue(rules.disease(Condition.FLU).complications().containsKey("pneumonia"));
        assertNotNull(start("gout", 300, 3, NaturalCases.StartPhase.INITIAL));
        assertTrue(data.getCompound("relapses").isEmpty());
    }

    @Test void retiredEntriesCannotOccupySlotsOrReappear() throws Exception {
        var json = JsonParser.parseString(legacy()).getAsJsonObject();
        var cold = json.getAsJsonObject("diseases").getAsJsonObject("cold");
        cold.addProperty("duration", 999);
        cold.getAsJsonObject("complications").addProperty("covid", .7);
        var parsed = BalanceMigration.read(new StringReader(json.toString()), false);
        assertEquals(999, parsed.disease(Condition.COLD).duration());
        assertFalse(parsed.disease(Condition.COLD).complications().containsKey("covid"));
        var state = start("cold", 300, 3, NaturalCases.StartPhase.INITIAL);
        state.putString("complication", "conjunctivitis");
        for (String id : List.of("covid", "flu1918", "conjunctivitis")) {
            assertNull(Condition.fromId(id));
            assertFalse(parsed.diseases().containsKey(id));
            data.getCompound("cases").put(id, new CompoundTag());
            data.getCompound("history").putBoolean(id, true);
            data.getCompound("immunity").putLong(id, 500);
        }
        data.getCompound("relapses").putLong("gout", 123);
        data.getCompound("cases").put("otitis", new CompoundTag());
        NaturalCases.migrateCatalog(data);
        assertEquals(Set.of("cold"), data.getCompound("cases").getAllKeys());
        assertEquals(Set.of("cold"), data.getCompound("history").getAllKeys());
        assertTrue(data.getCompound("immunity").isEmpty());
        assertTrue(data.getCompound("relapses").isEmpty());
        assertFalse(state.contains("complication"));
        assertTrue(state.getBoolean("rolledComplication"));
        assertEquals(1, NaturalCases.count(data, false));
    }

    @Test void foodOverridesAndTagsChooseOneSource() {
        var json = new com.google.gson.Gson().toJsonTree(rules).getAsJsonObject();
        var categories = json.getAsJsonObject("foodCategories");
        categories.addProperty("otro_mod:venison", "raw_meat");
        categories.addProperty("minecraft:chicken", "safe");
        var food = json.getAsJsonArray("food");
        food.add(JsonParser.parseString("{'items':['#pack:wild'],'chance':0.37,'farmersDelight':false}"));
        var entries = FoodRules.ordered(AcquisitionRules.parse(new StringReader(json.toString())));
        var match = FoodRules.resolve(entries, true, Set.of("otro_mod:venison", "#pack:wild")::contains);
        assertEquals(.04, match.chance());
        assertEquals("food_custom", match.origin());
        assertEquals(0, FoodRules.resolve(entries, true, Set.of("minecraft:chicken", "#c:foods/raw_chicken")::contains).chance());
        assertEquals(.37, FoodRules.resolve(entries, true, Set.of("minecraft:beef", "#pack:wild")::contains).chance());
        assertEquals("food_builtin", FoodRules.resolve(entries, true, Set.of("minecraft:beef", "#vitalis:safe")::contains).origin());
        assertEquals("food_local", FoodRules.resolve(entries, true, Set.of("#vitalis:cooked_food", "#c:foods/raw_chicken")::contains).origin());
        assertEquals("food_common", FoodRules.resolve(entries, true, "#c:foods/raw_meat"::equals).origin());
        assertEquals("food_farmer", FoodRules.resolve(entries, true, "farmersdelight:salmon_roll"::equals).origin());
        assertNull(FoodRules.resolve(entries, false, "farmersdelight:salmon_roll"::equals));
        assertNull(FoodRules.resolve(entries, true, "other:unknown"::equals));
        categories.addProperty("otro_mod:venison", "unknown");
        assertThrows(IllegalArgumentException.class, () -> AcquisitionRules.parse(new StringReader(json.toString())));
        categories.remove("otro_mod:venison");
        categories.addProperty("#wrong:tag", "safe");
        assertThrows(IllegalArgumentException.class, () -> AcquisitionRules.parse(new StringReader(json.toString())));
    }

    @Test void externalAndCanceledDeathsDoNotFinishCases() {
        assertFalse(NaturalDiseaseEvents.fatalPulse(false, false, true));
        assertFalse(NaturalDiseaseEvents.fatalPulse(true, true, true));
        assertFalse(NaturalDiseaseEvents.fatalPulse(true, false, false));
        assertTrue(NaturalDiseaseEvents.fatalPulse(true, false, true));
    }

    @Test void previousInstallationReceivesAllBundledChanges() throws Exception {
        var migrated = BalanceMigration.read(new StringReader(legacy()), true);
        var gson = new com.google.gson.Gson();
        assertEquals(gson.toJsonTree(rules), gson.toJsonTree(migrated));
        assertEquals(5, AcquisitionConfig.exposureSeconds());
        assertEquals(5, AcquisitionConfig.spontaneousSeconds());
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "exposureSeconds", 60);
        assertEquals(5, AcquisitionConfig.exposureSeconds());
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "spontaneousSeconds", 300);
        assertEquals(5, AcquisitionConfig.spontaneousSeconds());
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "exposureSeconds", 17);
        assertEquals(17, AcquisitionConfig.exposureSeconds());
        assertEquals(5, AcquisitionConfig.spontaneousSeconds());
    }

    @Test void customizedValuesAndExplicitProfilesSurvive() throws Exception {
        var json = JsonParser.parseString(legacy()).getAsJsonObject();
        var cold = json.getAsJsonObject("diseases").getAsJsonObject("cold");
        cold.addProperty("duration", 999);
        cold.addProperty("spontaneous", .123);
        json.getAsJsonArray("food").get(0).getAsJsonObject().addProperty("chance", .42);
        json.getAsJsonObject("rarity").addProperty("common", .7);
        var result = BalanceMigration.read(new StringReader(json.toString()), true);
        assertEquals(999, result.disease(Condition.COLD).duration());
        assertEquals(.123, result.disease(Condition.COLD).spontaneous());
        assertEquals(.42, result.food().getFirst().chance());
        assertEquals(.7, result.rarity().get("common"));
        assertEquals(.0003, result.disease(Condition.COLD).player());
        assertEquals(.03, BalanceMigration.read(new StringReader(json.toString()), false).disease(Condition.COLD).player());
        json.addProperty("balanceProfile", 1);
        assertEquals(.03, BalanceMigration.read(new StringReader(json.toString()), true).disease(Condition.COLD).player());
    }

    @Test void exposuresMatchTheApprovedScale() throws Exception {
        var old = AcquisitionRules.parse(new StringReader(legacy()));
        var spontaneous = Map.ofEntries(Map.entry("migraine", 90), Map.entry("cold", 60), Map.entry("flu", 50),
                Map.entry("bronchitis", 20), Map.entry("meniere", 20),
                Map.entry("appendicitis", 10), Map.entry("stones", 10), Map.entry("gout", 4),
                Map.entry("hypothyroidism", 2), Map.entry("arthritis", 2), Map.entry("asthma", 2));
        rules.diseases().forEach((id, rule) -> {
            assertEquals(spontaneous.getOrDefault(id, 0) / 1e6, rule.spontaneous());
            assertEquals(old.diseases().get(id).player() / 100, rule.player(), 1e-15);
        });
        old.rarity().forEach((id, risk) -> assertEquals(risk / 100, rules.rarity().get(id), 1e-15));
        for (int i = 0; i < old.environment().size(); i++) {
            var current = rules.environment().get(i);
            old.environment().get(i).chances().forEach((id, risk) ->
                    assertEquals(risk / 100, current.chances().get(id), 1e-15));
        }
        assertArrayEquals(new double[]{.08, .5, .8, .04, .02, 0, 0, .08, .04, .02, 0, 0,
                0, .08, 0, 0, .02, .04, 0, 0}, rules.food().stream().mapToDouble(AcquisitionRules.Food::chance).toArray());
    }

    @Test void foodProfileMigratesOnlyOldDefaults() throws Exception {
        var current = JsonParser.parseString(new String(getClass().getResourceAsStream("/vitalis-acquisition.json").readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        var previous = JsonParser.parseString(new String(getClass().getResourceAsStream("/migration/pre-food-balance.json").readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        current.addProperty("balanceProfile", 1);
        current.add("food", previous.getAsJsonArray("food"));
        current.getAsJsonArray("food").get(1).getAsJsonObject().addProperty("chance", .42);
        var migrated = BalanceMigration.read(new StringReader(current.toString()), true);
        assertEquals(0, migrated.food().get(10).chance());
        assertEquals(0, migrated.food().get(19).chance());
        current.addProperty("balanceProfile", 2);
        assertEquals(.25, BalanceMigration.read(new StringReader(current.toString()), true).food().get(2).chance());
        current.addProperty("balanceProfile", 1);
        assertEquals(.42, migrated.food().get(1).chance());
        assertEquals(.8, migrated.food().get(2).chance());
        assertEquals(0, migrated.food().get(5).chance());
        assertEquals(.25, BalanceMigration.read(new StringReader(current.toString()), false).food().get(2).chance());
    }

    @Test void testImmunityBlocksOnlySuccessfulNaturalRolls() {
        var hit = AcquisitionRoll.protectedOutcome(.01, new double[]{.2}, new double[]{.2});
        var miss = AcquisitionRoll.protectedOutcome(.9, new double[]{.2}, new double[]{.2});
        var equipment = AcquisitionRoll.protectedOutcome(.15, new double[]{.2}, new double[]{.1});
        assertFalse(Exposure.testImmunityBlocks(data, hit));
        data.putBoolean("testImmunity", true);
        var copy = data.copy();
        NaturalCases.protectRespawn(copy);
        assertTrue(Exposure.testImmunityBlocks(copy, hit));
        copy.putBoolean("testImmunity", false);
        assertFalse(Exposure.testImmunityBlocks(copy, hit));
        assertTrue(Exposure.testImmunityBlocks(data, hit));
        assertFalse(Exposure.testImmunityBlocks(data, miss));
        assertFalse(Exposure.testImmunityBlocks(data, equipment));
        assertTrue(data.getCompound("cases").isEmpty());
        assertTrue(data.getCompound("history").isEmpty());
    }

    @Test void asthmaCannotReduceHealthBelowOnePoint() {
        assertEquals(6f, NaturalDiseaseEvents.damageLimit(Condition.ASTHMA, 20f, 6f));
        assertEquals(6f, NaturalDiseaseEvents.damageLimit(Condition.ASTHMA, 20f, 12f));
        assertEquals(2f, NaturalDiseaseEvents.damageLimit(Condition.ASTHMA, 3f, 6f));
        assertEquals(0f, NaturalDiseaseEvents.damageLimit(Condition.ASTHMA, 1f, 6f));
        assertEquals(0f, NaturalDiseaseEvents.damageLimit(Condition.ASTHMA, .5f, 6f));
        assertEquals(6f, NaturalDiseaseEvents.damageLimit(Condition.PNEUMONIA, 1f, 6f));
    }

    @Test void tinyRollsAndProgressKeepTheirBoundaries() {
        double[] base = {.000002};
        double[] reduced = {.000001};
        assertEquals(-1, AcquisitionRoll.choose(base[0], base));
        assertEquals(0, AcquisitionRoll.choose(Math.nextDown(base[0]), base));
        assertTrue(AcquisitionRoll.protectedOutcome(.000001, base, reduced).prevented());
        assertFalse(AcquisitionRoll.protectedOutcome(Math.nextDown(.000001), base, reduced).prevented());
        assertEquals("0,0002%", DebugText.percent(base[0]));
        assertTrue(DebugText.interval(0, base[0], reduced[0], .00000199999).contains(label("precise")));
        assertEquals("0/60", DebugText.elapsed(10, 10, 70));
        assertEquals("30/60", DebugText.elapsed(10, 40, 70));
        assertEquals("60/60", DebugText.elapsed(10, 71, 70));
    }

    @Test void durationsGradesAndImmunityFollowCategory() throws Exception {
        var old = AcquisitionRules.parse(new StringReader(legacy()));
        var groups = Map.of(900, "cold sinusitis", 1800, "flu migraine stones shingles",
                1500, "bronchitis otitis anemia chickenpox swamp", 1200, "gastroenteritis meniere hypothyroidism arthritis gout",
                720, "asthma", 2400, "pneumonia plague", 2700, "malaria appendicitis", 2100, "sculk end");
        groups.forEach((duration, ids) -> {
            for (String id : ids.split(" ")) {
                var rule = rules.diseases().get(id);
                var previous = old.diseases().get(id);
                boolean critical = previous.severity()[4] > 0;
                assertEquals(duration.intValue(), rule.duration(), id);
                assertArrayEquals(previous.incubation(), rule.incubation());
                assertArrayEquals(new int[]{1, 3, 1}, rule.stages());
                assertArrayEquals(duration == 900 ? new double[]{.1, .6, .25, .05, 0}
                        : duration >= 2100 ? new double[]{.02, .13, .4, critical ? .35 : .45, critical ? .1 : 0}
                        : new double[]{.05, .3, .45, critical ? .18 : .2, critical ? .02 : 0}, rule.severity());
                assertEquals(critical ? 4 : 3, NaturalCases.severity(rule.severity(), Math.nextDown(1.0)));
                assertEquals(previous.immunity(), rule.immunity());
            }
        });
    }

    private CompoundTag start(String id, int seconds, int grade, NaturalCases.StartPhase phase) {
        return NaturalCases.start(random, data, Condition.fromId(id), rules.diseases().get(id), false, seconds, grade, phase);
    }

    @Test void brigadierParsesOldAndExtendedForms() {
        var dispatcher = new com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>();
        dispatcher.getRoot().addChild(NaturalDiseaseEvents.infectionArguments().build());
        for (String input : List.of("cold", "cold 300", "cold 300 3", "cold 300 3 acute",
                "cold 300 1 incubation", "cold 300 4 initial")) {
            var parsed = dispatcher.parse(input, null);
            assertFalse(parsed.getReader().canRead(), input);
            assertNotNull(parsed.getContext().getCommand());
            assertEquals("cold", parsed.getContext().getArguments().get("disease").getResult());
        }
        for (String input : List.of("cold 0", "cold -1", "cold 300 0", "cold 300 6", "cold 300 acute")) {
            assertTrue(dispatcher.parse(input, null).getReader().canRead(), input);
        }
    }

    @Test void defaultStartVariesAndExplicitStartKeepsTotal() {
        var durations = new java.util.HashSet<Long>();
        for (int i = 0; i < 50; i++) {
            var state = start("cold", 0, 0, NaturalCases.StartPhase.INCUBATION);
            assertTrue(state.getLong("end") >= 720 && state.getLong("end") <= 1080);
            durations.add(state.getLong("end"));
            NaturalCases.cancel(data);
        }
        assertTrue(durations.size() > 1);
        assertNull(start("cold", 62, 3, NaturalCases.StartPhase.INCUBATION));
        assertNull(start("cold", 300, 5, NaturalCases.StartPhase.ACUTE));
        assertNull(start("cold", 1, 3, NaturalCases.StartPhase.ACUTE));
        assertNull(start("cold", 2, 3, NaturalCases.StartPhase.INITIAL));
        var state = start("cold", 63, 3, NaturalCases.StartPhase.INCUBATION);
        assertEquals(60, state.getLong("onset"));
        assertEquals(61, state.getLong("acute"));
        assertEquals(62, state.getLong("recover"));
        assertEquals(63, state.getLong("end"));
        assertNull(start("flu", 300, 2, NaturalCases.StartPhase.INITIAL));
        NaturalCases.cancel(data);
        state = start("cold", 300, 3, NaturalCases.StartPhase.INITIAL);
        assertEquals(60, state.getLong("acute"));
        assertEquals(240, state.getLong("recover"));
        assertEquals(300, state.getLong("end"));
    }

    @Test void acuteStartRollsExactlyOnce() {
        var state = start("cold", 300, 3, NaturalCases.StartPhase.ACUTE);
        assertEquals(0, state.getLong("acute"));
        assertEquals(225, state.getLong("recover"));
        assertEquals(300, state.getLong("end"));
        assertEquals(2, state.getInt("severity"));
        NaturalCases.enterAcute(() -> .01, data, state, Condition.COLD, null, rules);
        NaturalCases.enterAcute(() -> fail(), data, state, Condition.COLD, null, rules);
        assertEquals(2, NaturalCases.advance(null, data.copy(), rules).size());
    }

    private void criticalFlu(double chance) {
        var rule = rules.disease(Condition.FLU);
        rule.severity()[4] = .1;
        rule.complications().put("pneumonia", chance);
    }

    @Test void gradeAndGlobalScaleBeneathSaturation() {
        criticalFlu(.25);
        for (int grade = 1; grade <= 5; grade++) {
            double limit = new double[]{0, .125, .25, .5, .75}[grade - 1];
            for (double draw : new double[]{0, .124, .125, .25, .49, .5, .749, .75}) {
                var state = start("flu", 300, grade, NaturalCases.StartPhase.ACUTE);
                NaturalCases.enterAcute(() -> draw, data, state, Condition.fromId("flu"), null, rules);
                assertEquals(draw < limit, state.contains("complication"));
                NaturalCases.cancel(data);
            }
        }
        criticalFlu(.5);
        for (int grade : List.of(4, 5)) {
            var state = start("flu", 300, grade, NaturalCases.StartPhase.ACUTE);
            NaturalCases.enterAcute(() -> Math.nextDown(1.0), data, state, Condition.fromId("flu"), null, rules);
            assertEquals("pneumonia", state.getString("complication"));
            NaturalCases.cancel(data);
        }
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "complicationMultiplier", 2.0);
        var state = start("cold", 300, 4, NaturalCases.StartPhase.ACUTE);
        NaturalCases.enterAcute(() -> .47, data, state, Condition.COLD, null, rules);
        assertTrue(state.contains("complication"));
    }

    @Test void fatalSecondaryOnlyEndsItsOwnCase() {
        criticalFlu(.25);
        VitalisTestConfig.load(AcquisitionConfig.SPEC, "allowSimultaneousDiseases", true);
        var state = start("flu", 300, 5, NaturalCases.StartPhase.ACUTE);
        NaturalCases.enterAcute(() -> 0, data, state, Condition.fromId("flu"), null, rules);
        var other = start("asthma", 300, 5, NaturalCases.StartPhase.ACUTE);
        NaturalCases.enterAcute(() -> fail(), data, other, Condition.fromId("asthma"), null, rules);
        var symptoms = NaturalCases.advance(null, data, rules);
        var secondary = symptoms.stream().filter(s -> s.condition().id.equals("pneumonia")).findFirst().orElseThrow();
        var saved = data.copy();
        NaturalCases.finishFatal(saved, secondary, rules);
        assertEquals(2, NaturalCases.count(saved, false));
        NaturalCases.finishFatal(data, secondary, rules);
        assertEquals(Set.of("asthma"), data.getCompound("cases").getAllKeys());
        assertTrue(data.getCompound("history").contains("flu"));
        assertTrue(data.getCompound("immunity").isEmpty());
        assertFalse(data.contains("protectedUntil"));
        NaturalCases.protectRespawn(data);
        assertEquals(121, data.copy().getLong("damageAfter"));
    }

    @Test void onlyColdShrinksGroupedSneezes() {
        assertEquals(.4f, Condition.COLD.signal.sneezeScale(true));
        assertEquals(.4f, Condition.SINUSITIS.signal.sneezeScale(true));
        assertEquals(1f, Condition.SINUSITIS.signal.sneezeScale(false));
        assertEquals(1f, Condition.Signal.COUGH.sneezeScale(true));
    }

    @Test void criticalPneumoniaKeepsItsPulseInEitherOrder() {
        var asthma = start("asthma", 300, 5, NaturalCases.StartPhase.ACUTE);
        var pneumonia = start("pneumonia", 300, 5, NaturalCases.StartPhase.ACUTE);
        var first = new NaturalCases.Symptoms(Condition.ASTHMA, asthma, 1000, 4, 300, null);
        var second = new NaturalCases.Symptoms(Condition.PNEUMONIA, pneumonia, 1000, 4, 300, null);
        assertSame(first, NaturalCases.selectPulse(null, first));
        assertSame(second, NaturalCases.selectPulse(first, second));
        assertSame(second, NaturalCases.selectPulse(second, first));
        assertSame(first, NaturalCases.selectPulse(first, new NaturalCases.Symptoms(Condition.PNEUMONIA, pneumonia, 400, 4, 10, null)));
        NaturalCases.finishFatal(data, second, rules);
        assertEquals(Set.of("asthma"), data.getCompound("cases").getAllKeys());
    }

    @Test void fatalCrisisPreservesPredisposition() {
        var state = start("asthma", 300, 5, NaturalCases.StartPhase.ACUTE);
        NaturalCases.enterAcute(() -> fail(), data, state, Condition.fromId("asthma"), null, rules);
        var pulse = NaturalCases.advance(null, data, rules).getFirst();
        NaturalCases.finishFatal(data, pulse, rules);
        assertTrue(data.getCompound("cases").isEmpty());
        assertTrue(data.getCompound("history").contains("asthma"));
        assertEquals(1 + rules.diseases().get("asthma").relapseSeconds(), data.getCompound("relapses").getLong("asthma"));
        assertFalse(data.contains("recoveryUntil"));
    }

    @Test void serverStatusesDistinguishMissingDisabledAndExcluded() {
        assertEquals(label("missing"), DebugText.integration(false, true, true, ""));
        assertEquals(label("config_off"), DebugText.integration(true, false, true, ""));
        assertEquals(label("error"), DebugText.integration(true, true, false, ""));
        assertEquals(label("active") + " · " + label("excluded"), DebugText.integration(true, true, true, label("excluded")));
        assertEquals(label("active") + " · " + label("winter"), DebugText.integration(true, true, true, Exposure.seasonName(3)));
    }
}

package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FoodConfigTest {
    @TempDir Path directory;

    private Path path() { return directory.resolve(AcquisitionFiles.FOOD); }

    private JsonObject clean() throws IOException {
        return BalanceMigration.resource(AcquisitionFiles.FOOD);
    }

    private JsonObject saved() throws IOException {
        return JsonParser.parseString(Files.readString(path())).getAsJsonObject();
    }

    @Test void newInstallContainsOnlySixRisksAndAnEmptyMap() throws Exception {
        var entries = FoodRules.ordered(AcquisitionFiles.load(directory, true));
        assertEquals(Set.of("categories", "customFoods"), saved().keySet());
        assertEquals(0, saved().getAsJsonObject("customFoods").size());
        assertEquals(6, saved().getAsJsonObject("categories").size());
        assertEquals(FoodRules.ordered(AcquisitionRules.defaults()), entries);
        assertNull(FoodRules.resolve(entries, true, "unknown:item"::equals));
        assertEquals(0, FoodRules.resolve(entries, true, "minecraft:apple"::equals).chance());
    }

    @Test void categoryChangesReachVanillaFarmerCustomIdsAndBothTagFamilies() throws Exception {
        var file = clean();
        file.getAsJsonObject("categories").addProperty("raw_meat", .31);
        file.getAsJsonObject("customFoods").addProperty("future:steak", "raw_meat");
        file.getAsJsonObject("customFoods").addProperty("minecraft:chicken", "safe");
        String original = file.toString();
        Files.writeString(path(), original);
        var entries = FoodRules.ordered(AcquisitionFiles.load(directory, true));
        for (String id : List.of("minecraft:beef", "minecraft:rabbit", "farmersdelight:bacon", "future:steak",
                "#c:foods/raw_meat", "#vitalis:raw_meat")) {
            assertEquals(.31, FoodRules.resolve(entries, true, id::equals).chance());
        }
        assertNull(FoodRules.resolve(entries, false, "farmersdelight:bacon"::equals));
        assertEquals(0, FoodRules.resolve(entries, true, Set.of("minecraft:chicken", "#c:foods/raw_meat")::contains).chance());
        assertEquals("food_builtin", FoodRules.resolve(entries, true, "minecraft:beef"::equals).origin());
        assertEquals(entries, FoodRules.ordered(AcquisitionFiles.load(directory, false)));
        assertEquals(original, Files.readString(path()));
    }

    @Test void independentFactoryProfilesPreserveEveryDecisionWithBothPolicies() throws Exception {
        for (String profile : List.of("2", "1", "legacy")) {
            var old = BalanceMigration.resource(FoodConfig.CATALOG);
            if (!profile.equals("2")) {
                var prior = BalanceMigration.resource(profile.equals("1")
                        ? "migration/pre-food-balance.json" : "migration/pre-balance.json");
                old.add("food", prior.get("food"));
                old.addProperty("balanceProfile", profile);
            }
            Files.writeString(path(), old.toString());
            for (boolean migrate : List.of(true, false, true)) {
                var expected = BalanceMigration.read(BalanceMigration.resource(AcquisitionRules.FILE), old, migrate);
                var actual = AcquisitionFiles.load(directory, migrate);
                assertEquals(FoodRules.ordered(expected), FoodRules.ordered(actual));
                assertFalse(saved().has("advancedRules"));
                assertFalse(saved().has("ruleOrder"));
                if (profile.equals("2")) assertEquals(clean(), saved());
            }
        }
    }

    @Test void mixedRulesKeepOverridesMissingSelectorsAndOrderAcrossRestarts() throws Exception {
        var old = BalanceMigration.resource(FoodConfig.CATALOG);
        var list = old.getAsJsonArray("food");
        list.remove(2);
        list.get(0).getAsJsonObject().addProperty("chance", .63);
        list.add(JsonParser.parseString("""
                {"items":["#pack:wild","pack:chop"],"chance":0.21,"farmersDelight":true}
                """));
        list.add(JsonParser.parseString("""
                {"items":["#pack:wild"],"chance":0.32,"farmersDelight":false}
                """));
        old.getAsJsonObject("foodCategories").addProperty("pack:chop", "safe");
        Files.writeString(path(), old.toString());
        var expected = FoodRules.ordered(BalanceMigration.read(BalanceMigration.resource(AcquisitionRules.FILE), old, true));
        var entries = FoodRules.ordered(AcquisitionFiles.load(directory, true));
        assertEquals(expected, entries);
        assertEquals(3, saved().getAsJsonArray("advancedRules").size());
        assertNull(FoodRules.resolve(entries, true, "minecraft:rotten_flesh"::equals));
        assertEquals(.21, FoodRules.resolve(entries, true, "#pack:wild"::equals).chance());
        assertEquals(.32, FoodRules.resolve(entries, false, "#pack:wild"::equals).chance());
        assertEquals(0, FoodRules.resolve(entries, true, "pack:chop"::equals).chance());
        assertEquals(entries, FoodRules.ordered(AcquisitionFiles.load(directory, true)));
        try (var files = Files.list(directory)) {
            var copies = files.filter(p -> p.toString().endsWith(".bak")).toList();
            assertEquals(1, copies.size());
            assertEquals(old.toString(), Files.readString(copies.getFirst()));
        }
    }

    @Test void advancedRuleMatchingAnOldFactoryChanceStaysLiteral() throws Exception {
        var file = clean();
        file.addProperty("balanceProfile", 1);
        file.add("advancedRules", JsonParser.parseString("""
                [{"items":["minecraft:rotten_flesh"],"chance":0.25,"farmersDelight":false}]
                """));
        Files.writeString(path(), file.toString());
        for (boolean migrate : List.of(true, false, true)) {
            var rules = AcquisitionFiles.load(directory, migrate);
            assertEquals(migrate ? .8 : .25, rules.food().get(2).chance());
            assertEquals(.25, rules.food().getLast().chance());
            assertEquals(.25, FoodRules.resolve(FoodRules.ordered(rules), true, "minecraft:rotten_flesh"::equals).chance());
            assertEquals(file, saved());
        }
    }

    @Test void invalidSimplifiedFilesLeaveBothOriginalsIntact() throws Exception {
        var general = directory.resolve(AcquisitionRules.FILE);
        var combined = BalanceMigration.resource(AcquisitionRules.FILE);
        combined.add("food", BalanceMigration.resource(FoodConfig.CATALOG).get("food"));
        Files.writeString(general, combined.toString());
        for (String key : List.of("safe", "raw_meat", "raw_fish", "rotten_food", "customFoods", "advancedRules")) {
            var file = clean();
            var risks = file.getAsJsonObject("categories");
            switch (key) {
                case "safe" -> risks.addProperty(key, .1);
                case "raw_meat" -> risks.addProperty(key, 1.01);
                case "raw_fish" -> risks.addProperty(key, -.1);
                case "rotten_food" -> risks.remove(key);
                case "customFoods" -> file.addProperty(key, true);
                case "advancedRules" -> file.add(key, JsonParser.parseString("[{}]"));
            }
            Files.writeString(path(), file.toString());
            assertThrows(IOException.class, () -> AcquisitionFiles.load(directory, true));
            assertEquals(file, saved());
            assertEquals(combined.toString(), Files.readString(general));
        }
    }
}

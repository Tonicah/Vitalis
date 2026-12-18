package es.tonicah.vitalis;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AcquisitionFilesTest {
    @TempDir Path directory;

    private Path general() { return directory.resolve(AcquisitionRules.FILE); }
    private Path food() { return directory.resolve(AcquisitionFiles.FOOD); }

    private JsonObject combined() throws IOException {
        var general = BalanceMigration.resource(AcquisitionRules.FILE);
        BalanceMigration.resource(FoodConfig.CATALOG).entrySet().forEach(e -> general.add(e.getKey(), e.getValue()));
        return general;
    }

    private List<Path> backups() throws IOException {
        try (var files = Files.list(directory)) {
            return files.filter(file -> file.toString().endsWith(".bak")).toList();
        }
    }

    @Test void cleanInstallProducesDisjointStableFiles() throws Exception {
        var installed = AcquisitionFiles.load(directory, true);
        String first = Files.readString(general());
        String second = Files.readString(food());
        assertEquals(BalanceMigration.resource(AcquisitionRules.FILE), JsonParser.parseString(first));
        assertEquals(BalanceMigration.resource(AcquisitionFiles.FOOD), JsonParser.parseString(second));
        assertFalse(first.contains("\"food\""));
        assertFalse(first.contains("foodCategories"));
        assertFalse(second.contains("diseases"));
        assertEquals(AcquisitionRules.defaults().food(), installed.food());
        assertEquals(installed.food(), AcquisitionFiles.load(directory, true).food());
        assertEquals(first, Files.readString(general()));
        assertEquals(second, Files.readString(food()));
        assertTrue(backups().isEmpty());
    }

    @Test void unversionedSettingsRetainRawValuesAndIndependentMigration() throws Exception {
        var old = BalanceMigration.resource("migration/pre-balance.json");
        old.getAsJsonObject("rarity").addProperty("common", .7);
        old.getAsJsonArray("food").get(0).getAsJsonObject().addProperty("chance", .42);
        old.addProperty("extra", "preserve");
        Files.writeString(general(), old.toString());
        var expected = BalanceMigration.read(new StringReader(old.toString()), true);
        var raw = AcquisitionFiles.load(directory, false);
        assertEquals(AcquisitionRules.parse(new StringReader(old.toString())).food(), raw.food());
        assertEquals(old.toString(), Files.readString(backups().getFirst()));
        old.remove("food");
        old.remove("foodCategories");
        assertEquals(old, JsonParser.parseString(Files.readString(general())));
        for (int i = 0; i < 2; i++) {
            var next = AcquisitionFiles.load(directory, true);
            assertEquals(expected.food(), next.food());
            assertEquals(expected.rarity(), next.rarity());
            assertEquals(.42, next.food().getFirst().chance());
        }
        assertEquals(raw.food(), AcquisitionFiles.load(directory, false).food());
        assertEquals(1, backups().size());
    }

    @Test void firstProfileUpgradesOnlyFactoryChances() throws Exception {
        var old = combined();
        old.addProperty("balanceProfile", 1);
        old.add("food", BalanceMigration.resource("migration/pre-food-balance.json").get("food"));
        old.getAsJsonArray("food").get(1).getAsJsonObject().addProperty("chance", .42);
        Files.writeString(general(), old.toString());
        var next = AcquisitionFiles.load(directory, true);
        assertEquals(.42, next.food().get(1).chance());
        assertEquals(.8, next.food().get(2).chance());
        assertEquals(.25, AcquisitionFiles.load(directory, false).food().get(2).chance());
        assertEquals(next.food(), AcquisitionFiles.load(directory, true).food());
    }

    @Test void customCategoriesWinWithoutDoublingRules() throws Exception {
        var old = combined();
        old.getAsJsonObject("foodCategories").addProperty("example:cuts", "safe");
        old.getAsJsonArray("food").add(JsonParser.parseString("""
                {"items":["example:cuts","#example:raw"],"chance":0.37,"farmersDelight":true}
                """));
        Files.writeString(general(), old.toString());
        var next = AcquisitionFiles.load(directory, true);
        var entries = FoodRules.ordered(next);
        assertEquals(0d, FoodRules.resolve(entries, true, "example:cuts"::equals).chance());
        assertEquals(.37, FoodRules.resolve(entries, true, "#example:raw"::equals).chance());
        assertNull(FoodRules.resolve(entries, false, "#example:raw"::equals));
        assertEquals(old.getAsJsonArray("food").size(), next.food().size());
        assertEquals(entries, FoodRules.ordered(AcquisitionFiles.load(directory, true)));
    }

    @Test void separateFileAlwaysWinsEvenOverOldProfile() throws Exception {
        var old = combined();
        old.addProperty("balanceProfile", 1);
        old.getAsJsonObject("foodCategories").addProperty("example:cuts", "safe");
        Files.writeString(general(), old.toString());
        String custom = """
                {"balanceProfile":2,"food":[{"items":["minecraft:rotten_flesh"],"chance":0.25,"farmersDelight":false}]}
                """;
        Files.writeString(food(), custom);
        var next = AcquisitionFiles.load(directory, true);
        assertEquals(1, next.food().size());
        assertEquals(.25, next.food().getFirst().chance());
        assertTrue(next.foodCategories().isEmpty());
        assertEquals(2, backups().size());
        var originals = new java.util.HashSet<String>();
        for (var backup : backups()) originals.add(Files.readString(backup));
        assertEquals(java.util.Set.of(custom, old.toString()), originals);
        var simplified = Files.readString(food());
        assertEquals(next.food(), AcquisitionFiles.load(directory, true).food());
        assertEquals(simplified, Files.readString(food()));
        assertEquals(2, backups().size());
    }

    @Test void invalidFoodCannotTriggerCleanupOrFallback() throws Exception {
        String old = combined().toString();
        Files.writeString(general(), old);
        for (var invalid : List.of("{", "{}", "{\"food\":[{\"items\":[]}]}", "{\"food\":[]}{}")) {
            Files.writeString(food(), invalid);
            assertThrows(IOException.class, () -> AcquisitionFiles.load(directory, true));
            assertEquals(old, Files.readString(general()));
            assertEquals(invalid, Files.readString(food()));
        }
        assertTrue(backups().isEmpty());
    }

    @Test void invalidLegacyChanceLeavesNoPartialMigration() throws Exception {
        var old = combined();
        old.getAsJsonArray("food").get(0).getAsJsonObject().addProperty("chance", 1.1);
        Files.writeString(general(), old.toString());
        assertThrows(IllegalArgumentException.class, () -> AcquisitionFiles.load(directory, true));
        assertEquals(old.toString(), Files.readString(general()));
        assertTrue(Files.notExists(food()));
        assertTrue(backups().isEmpty());
    }
}

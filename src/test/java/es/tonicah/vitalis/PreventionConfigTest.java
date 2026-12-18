package es.tonicah.vitalis;

import static es.tonicah.vitalis.AcquisitionRules.Route.*;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PreventionConfigTest {
    @TempDir Path directory;

    private Path file() { return directory.resolve(Clothing.FILE); }

    private Clothing load() throws Exception {
        var gear = AcquisitionRules.defaults().gear();
        return Clothing.load(file(), gear, gear);
    }

    private List<Path> backups() throws Exception {
        try (var paths = Files.list(directory)) {
            return paths.filter(path -> path.toString().endsWith(".bak")).toList();
        }
    }

    @Test void foodIgnoresEverySeasonButKeepsGlobalScaling() throws Exception {
        var rules = AcquisitionRules.defaults();
        var seasons = rules.disease(Condition.GASTROENTERITIS).seasons();
        for (int season = -1; season < 4; season++) {
            for (var entry : FoodRules.ordered(rules)) {
                assertEquals(entry.chance(), Exposure.exposureRisk(FOOD, entry.chance(), 1, season, seasons));
            }
            assertEquals(.185, Exposure.exposureRisk(FOOD, .37, .5, season, new double[]{0, 3, 5, 0}));
            assertEquals(0, Exposure.exposureRisk(FOOD, .8, 0, season, seasons));
        }
    }

    @Test void otherRoutesKeepTheirSeasonalWeights() {
        double[] weights = {0, 2, 1, .5};
        for (var route : List.of(ENVIRONMENT, SPONTANEOUS, PROXIMITY, MINING)) {
            for (int season = 0; season < 4; season++) {
                assertEquals(.12 * weights[season], Exposure.exposureRisk(route, .06, 2, season, weights));
            }
            assertEquals(.12, Exposure.exposureRisk(route, .06, 2, -1, weights));
        }
    }

    @Test void cleanAndMigratedFactoryProfilesMatchExactly() throws Exception {
        var installed = load();
        var fresh = AcquisitionFiles.read(file());
        assertEquals(Set.of("maxProtection", "clothing", "customEquipment", "customTags"), fresh.keySet());
        assertEquals(13, fresh.getAsJsonObject("clothing").size());
        assertEquals(4, fresh.getAsJsonObject("customEquipment").size());
        assertFalse(fresh.toString().contains("wearOnPrevention"));
        assertTrue(backups().isEmpty());
        var old = BalanceMigration.resource("migration/clothing-01b.json");
        assertEquals(Clothing.parse(old, installed.legacy()), installed);
        Files.writeString(file(), old.toString());
        assertEquals(installed, load());
        assertEquals(fresh, AcquisitionFiles.read(file()));
        assertEquals(installed, load());
        assertEquals(1, backups().size());
        assertEquals(old.toString(), Files.readString(backups().getFirst()));
    }

    @Test void compactDefaultsAndOverridesSurviveClientSync() throws Exception {
        String config = """
                {"maxProtection":82,"clothing":{"wool_hat":{"cold":29},
                 "vitalis:wool_scarf":{"cold":20,"wearOnPrevention":false}},
                 "customEquipment":{"other:coat":{"rain":52},"other:hat":{"cold":15,"wearOnPrevention":true}},
                 "customTags":{"other:boots":{"rain":41},"other:shoes":{"water":33,"wearOnPrevention":true}}}
                """;
        Files.writeString(file(), config);
        var data = Clothing.decode(load().encode());
        assertTrue(data.items().get("vitalis:wool_hat").wearOnPrevention());
        assertFalse(data.items().get("vitalis:wool_scarf").wearOnPrevention());
        assertFalse(data.resolve("other:coat", tag -> true).wearOnPrevention());
        assertTrue(data.resolve("other:hat", tag -> true).wearOnPrevention());
        assertFalse(data.resolve("unknown:item", tag -> true).wearOnPrevention());
        assertTrue(data.resolve("unknown:item", "other:shoes"::equals).wearOnPrevention());
        assertEquals(.52, data.resolve("other:coat", tag -> true).reduction(Set.of("rain")));
        assertEquals(.18, data.remaining(.01), 1e-10);
        assertEquals(config, Files.readString(file()));
        assertTrue(backups().isEmpty());
    }

    @Test void legacyExceptionsAndMissingPiecesSurviveTwoRestarts() throws Exception {
        String old = """
                {"maxProtection":73.5,"items":{
                  "vitalis:wool_hat":{"protection":{"cold":25.5},"wearOnPrevention":false},
                  "vitalis:raincoat":{"protection":{"rain":55}},
                  "pack:coat":{"protection":{"cold":22,"rain":65},"wearOnPrevention":true}},
                 "tags":{"pack:winter":{"protection":{"cold":40},"wearOnPrevention":true},
                         "pack:rain":{"protection":{"rain":35}}}}
                """;
        Files.writeString(file(), old);
        var migrated = load();
        assertEquals(Clothing.parse(JsonParser.parseString(old).getAsJsonObject(), migrated.legacy()), migrated);
        var compact = AcquisitionFiles.read(file());
        assertFalse(compact.has("items"));
        assertFalse(compact.has("tags"));
        assertEquals(2, compact.getAsJsonObject("clothing").size());
        assertFalse(compact.getAsJsonObject("clothing").getAsJsonObject("wool_hat").get("wearOnPrevention").getAsBoolean());
        assertEquals(migrated, load());
        assertEquals(migrated, load());
        assertEquals(1, backups().size());
        assertEquals(old, Files.readString(backups().getFirst()));
    }

    @Test void malformedAndAmbiguousFilesAreNeverReplaced() throws Exception {
        for (String invalid : List.of("{", "{\"maxProtection\":100,\"items\":{}}",
                "{\"items\":{},\"customTags\":{}}",
                "{\"items\":{\"pack:boots\":{\"protection\":{\"water\":-1}}}}")) {
            Files.writeString(file(), invalid);
            load();
            assertEquals(invalid, Files.readString(file()));
            assertTrue(backups().isEmpty());
        }
    }
}

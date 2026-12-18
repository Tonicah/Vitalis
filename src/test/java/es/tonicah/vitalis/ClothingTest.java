package es.tonicah.vitalis;

import static es.tonicah.vitalis.AcquisitionRules.Route.*;
import static es.tonicah.vitalis.AcquisitionRules.Trigger.*;
import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.entity.EquipmentSlot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClothingTest {
    @TempDir Path temp;

    private Clothing defaults() throws Exception {
        var gear = AcquisitionRules.defaults().gear();
        return Clothing.load(temp.resolve(Clothing.FILE), gear, gear);
    }

    @Test void priorityAndExternalWear() {
        var data = Clothing.parse(JsonParser.parseString("""
                {"maxProtection":100,"items":{
                  "test:jacket":{"protection":{"cold":40,"rain":65},"wearOnPrevention":true},
                  "bad id":{"protection":{}},
                  "test:wrong":{"protection":{"cold":101}},
                  "test:unknown":{"protection":{"wind":12}}},
                 "tags":{"z:last":{"protection":{"rain":10}},"a:first":{"protection":{"rain":35}}}}
                """).getAsJsonObject(), List.of());
        assertEquals(95, data.maxProtection());
        assertEquals(1, data.items().size());
        var copy = Clothing.decode(data.encode());
        var jacket = copy.resolve("test:jacket", tag -> true);
        assertTrue(jacket.wearOnPrevention());
        assertEquals(.65, jacket.reduction(Set.of("cold", "rain")));
        assertFalse(copy.resolve("other:item", tag -> true).wearOnPrevention());
        assertEquals(.35, copy.resolve("other:item", tag -> true).reduction(Set.of("rain")));
        assertNull(copy.resolve("missing:item", tag -> false));
    }

    @Test void migrationPreservesCustomGearAndFiles() throws Exception {
        var base = AcquisitionRules.defaults().gear();
        var custom = new java.util.ArrayList<>(base);
        var mask = base.getFirst();
        custom.set(0, new AcquisitionRules.Gear(mask.items(), mask.routes(), mask.triggers(), true, .32, "head"));
        var path = temp.resolve(Clothing.FILE);
        var migrated = Clothing.load(path, custom, base);
        assertFalse(migrated.items().containsKey("vitalis:basic_mask"));
        assertTrue(migrated.legacy().contains(custom.getFirst()));
        String file = "{\"maxProtection\":70,\"items\":{},\"tags\":{}}";
        Files.writeString(path, file);
        assertEquals(.30, Clothing.load(path, custom, base).remaining(.02), 1e-10);
        try (var files = Files.list(temp)) {
            var backups = files.filter(p -> p.toString().endsWith(".bak")).toList();
            assertEquals(1, backups.size());
            assertEquals(file, Files.readString(backups.getFirst()));
        }
        var converted = Files.readString(path);
        assertTrue(Clothing.load(path, custom, base).items().isEmpty());
        assertEquals(converted, Files.readString(path));
    }

    @Test void fourOutfitsAndCap() throws Exception {
        var data = defaults();
        for (String factor : List.of("heat", "cold", "rain", "insects")) {
            double product = 1;
            for (var entry : data.items().entrySet()) {
                if (entry.getKey().startsWith("vitalis:")) product *= 1 - entry.getValue().reduction(Set.of(factor));
            }
            assertEquals(switch (factor) {
                case "heat" -> .74;
                case "cold" -> .844;
                case "rain" -> .8375;
                default -> .825;
            }, 1 - data.remaining(product), 1e-10);
        }
        assertEquals(.05, data.remaining(.001), 1e-10);
    }

    @Test void routesAndSwampWater() throws Exception {
        var mask = defaults().items().get("vitalis:advanced_mask");
        assertEquals(0, mask.reduction(Clothing.factors("malaria", ENVIRONMENT, SWAMP, true, true)));
        assertEquals(Set.of("insects"), Clothing.factors("malaria", ENVIRONMENT, BIOME, false, false));
        assertEquals(Set.of("swamp", "water"), Clothing.factors("swamp", ENVIRONMENT, SWAMP, false, true));
        assertEquals(Set.of("swamp"), Clothing.factors("swamp", ENVIRONMENT, SWAMP, false, false));
        assertEquals(Set.of("water"), Clothing.factors("gastroenteritis", ENVIRONMENT, WATER, false, true));
        assertTrue(Clothing.factors("cold", FOOD, null, true, true).isEmpty());
        assertEquals(.85, mask.reduction(Clothing.factors("cold", PROXIMITY, null, true, false)));
        assertEquals(.85, mask.reduction(Clothing.factors("asthma", AcquisitionRules.Route.MINING,
                AcquisitionRules.Trigger.MINING, true, false)));
    }

    @Test void contributorsUseSamePointAndNeverRepeat() {
        var hat = new Exposure.Protection(null, EquipmentSlot.HEAD, .35);
        var external = new Exposure.Protection(null, EquipmentSlot.CHEST, .65, false);
        var result = AcquisitionRoll.protectedOutcome(.15, new double[]{.20}, new double[]{.13});
        assertTrue(result.prevented());
        var both = new Exposure.Contribution(Condition.COLD, .2, List.of(external, hat));
        assertEquals(List.of(hat), Exposure.contributors(List.of(both, both), Condition.COLD, .15));
        assertTrue(Exposure.contributors(List.of(both), Condition.MALARIA, .15).isEmpty());
        assertTrue(Exposure.contributors(List.of(both), Condition.COLD, .2).isEmpty());
    }

    @Test void slotFallbacksAndCatalog() throws Exception {
        var data = defaults();
        var slots = new HashSet<String>();
        int recipes = 0;
        for (var garment : Garment.values()) {
            assertFalse(garment.accepts(null, EquipmentSlot.MAINHAND));
            assertFalse(garment.accepts(null, null));
            assertNotNull(getClass().getResource("/assets/vitalis/textures/item/" + garment.id + ".png"));
            if (garment.id.startsWith("bio_")) continue;
            assertTrue(garment.accepts(garment.slot, null));
            slots.add(garment.slot);
            assertTrue(data.items().containsKey("vitalis:" + garment.id));
            if (garment.vanilla != null) assertTrue(garment.accepts(null, garment.vanilla));
            if (garment.id.endsWith("_mask")) continue;
            assertNotNull(getClass().getResource("/data/vitalis/recipe/" + garment.id + ".json"));
            recipes++;
        }
        assertEquals(11, recipes);
        assertEquals(6, slots.size());
        assertTrue(Garment.BASIC_MASK.accepts("head", null));
        assertFalse(Garment.MOSQUITO_VEIL.accepts("head", null));
        assertNull(Garment.WOOL_SCARF.vanilla);
    }
    @Test void faceWinsEvenWhenHiddenAndSuitRemainsFunctional() {
        var old = new Outfit(null, null, "head", true, Garment.BASIC_MASK);
        var face = new Outfit(null, null, "face", false, Garment.ADVANCED_MASK);
        var helmet = new Outfit(null, EquipmentSlot.HEAD, null, true, Garment.BASIC_MASK);
        var suit = new Outfit(null, EquipmentSlot.CHEST, null, true, Garment.BIO_SUIT);
        var coat = new Outfit(null, null, "body", true, Garment.WINTER_COAT);
        var pieces = new java.util.ArrayList<>(List.of(helmet, old, face, suit, coat));
        Outfit.select(pieces);
        assertEquals(List.of(face, coat, suit), pieces);
        pieces = new java.util.ArrayList<>(List.of(helmet, old));
        Outfit.select(pieces);
        assertEquals(List.of(old), pieces);
    }

    @Test void profilesAndDebugUseLocalizedFactors() throws Exception {
        var session = new DebugMonitor.Session();
        assertEquals(DebugText.label("na"), session.lastRisk);
        assertEquals(DebugText.label("na"), session.lastWear);
        for (String locale : List.of("es_es", "en_us")) {
            var language = JsonParser.parseString(Files.readString(Path.of("src/main/resources/assets/vitalis/lang",
                    locale + ".json"))).getAsJsonObject();
            for (String factor : Clothing.FACTORS) assertTrue(language.has("debug.vitalis.factor_" + factor));
            for (var garment : Garment.values()) {
                assertTrue(language.has("item.vitalis." + garment.id));
                assertTrue(language.has("debug.vitalis.slot_" + garment.slot));
            }
            for (String key : List.of("gear", "last_risk", "last_wear", "active_factors")) {
                assertTrue(language.has("debug.vitalis." + key));
            }
        }
    }
}

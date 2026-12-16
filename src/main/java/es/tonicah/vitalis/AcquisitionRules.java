package es.tonicah.vitalis;

import com.google.gson.Gson;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

record AcquisitionRules(Map<String, Disease> diseases, List<Mob> mobs, List<Environment> environment,
                        List<Food> food, List<Gear> gear, List<String> miningBlocks,
                        Map<String, Double> rarity) {
    enum Route { PROXIMITY, ENVIRONMENT, MINING, FOOD, SPONTANEOUS }
    enum Trigger { BIOME, SWAMP, DIMENSION, COLD, TEMPERATE, HOT, RAIN, WATER, MINING }

    record Disease(int[] incubation, int duration, int[] stages, double[] severity, int immunity,
                   double spontaneous, double player, boolean presymptomatic, boolean respiratory,
                   double[] seasons, Map<String, Double> complications, boolean chronic, int relapseSeconds) {}
    record Mob(List<String> entities, Map<String, String> conditions) {}
    record Environment(Trigger trigger, List<String> locations, Map<String, Double> chances) {}
    record Food(List<String> items, double chance, boolean farmersDelight) {}
    record Gear(List<String> items, Set<Route> routes, Set<Trigger> triggers, boolean respiratory,
                double reduction, String slot) {}

    private static final Gson GSON = new Gson();
    private static final String FILE = "vitalis-acquisition.json";

    static AcquisitionRules load() {
        Path path = FMLPaths.CONFIGDIR.get().resolve(FILE);
        try (var defaults = AcquisitionRules.class.getResourceAsStream("/" + FILE)) {
            if (Files.notExists(path)) Files.copy(Objects.requireNonNull(defaults), path);
            try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                return GSON.fromJson(reader, AcquisitionRules.class).validated();
            }
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().error("Vitalis: reglas inválidas en {}. Adquisición natural desactivada.", path, error);
            return null;
        }
    }

    static AcquisitionRules defaults() throws IOException {
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                AcquisitionRules.class.getResourceAsStream("/" + FILE)), StandardCharsets.UTF_8)) {
            return GSON.fromJson(reader, AcquisitionRules.class).validated();
        }
    }

    Disease disease(Condition condition) {
        return diseases.get(condition.id);
    }

    AcquisitionRules validated() {
        var ids = new HashSet<String>();
        for (Condition condition : Condition.values()) ids.add(condition.id);
        require(diseases.keySet().equals(ids), "diseases");
        for (var entry : diseases.entrySet()) {
            var rule = entry.getValue();
            String id = entry.getKey();
            require(rule.incubation.length == 2 && rule.incubation[0] >= 0
                    && rule.incubation[0] <= rule.incubation[1] && rule.incubation[1] < rule.duration, id);
            require(rule.duration <= 86400 && rule.immunity >= 0 && rule.immunity <= 604800, id);
            require(rule.stages.length == 3 && Arrays.stream(rule.stages).allMatch(n -> n > 0 && n <= 86400), id);
            require(rule.severity.length == 5 && Arrays.stream(rule.severity).sum() > 0, id);
            for (double chance : rule.severity) probability(chance, id);
            probability(rule.spontaneous, id);
            probability(rule.player, id);
            require(rule.seasons.length == 4 && Arrays.stream(rule.seasons)
                    .allMatch(n -> Double.isFinite(n) && n >= 0 && n <= 100), id);
            require(rule.relapseSeconds >= 0 && rule.relapseSeconds <= 604800, id);
            validateChances(rule.complications, ids, id);
        }
        rarity.forEach((name, chance) -> probability(chance, name));
        for (Mob mob : mobs) {
            selectors(mob.entities);
            require(ids.containsAll(mob.conditions.keySet()), "mobs.conditions");
            require(rarity.keySet().containsAll(mob.conditions.values()), "mobs.rarity");
        }
        for (Environment rule : environment) {
            Objects.requireNonNull(rule.trigger);
            selectors(rule.locations);
            validateChances(rule.chances, ids, "environment");
        }
        for (Food rule : food) {
            selectors(rule.items);
            probability(rule.chance, "food");
        }
        for (Gear rule : gear) {
            selectors(rule.items);
            probability(rule.reduction, "gear");
            require(!rule.routes.isEmpty(), "gear.routes");
            require(!rule.triggers.contains(null), "gear.triggers");
            require(Set.of("head", "chest", "legs", "feet", "curios").contains(rule.slot), "gear.slot");
        }
        selectors(miningBlocks);
        return this;
    }

    private static void validateChances(Map<String, Double> chances, Set<String> ids, String field) {
        require(ids.containsAll(chances.keySet()), field);
        chances.values().forEach(chance -> probability(chance, field));
    }

    private static void selectors(List<String> values) {
        for (String value : values) {
            require(ResourceLocation.tryParse(value.startsWith("#") ? value.substring(1) : value) != null, value);
        }
    }

    private static void probability(double value, String field) {
        require(Double.isFinite(value) && value >= 0 && value <= 1, field);
    }

    private static void require(boolean valid, String field) {
        if (!valid) throw new IllegalArgumentException(field);
    }
}

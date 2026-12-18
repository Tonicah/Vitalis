package es.tonicah.vitalis;

import com.google.gson.Gson;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

record AcquisitionRules(Map<String, Disease> diseases, List<Mob> mobs, List<Environment> environment,
                        List<Food> food, List<Gear> gear, List<String> miningBlocks,
                        Map<String, Double> rarity, Map<String, String> foodCategories,
                        Map<String, Double> foodRisks, Set<Integer> explicitFood) {
    AcquisitionRules(Map<String, Disease> diseases, List<Mob> mobs, List<Environment> environment,
                     List<Food> food, List<Gear> gear, List<String> miningBlocks,
                     Map<String, Double> rarity, Map<String, String> foodCategories) {
        this(diseases, mobs, environment, food, gear, miningBlocks, rarity, foodCategories, FoodRules.RISKS, Set.of());
    }

    AcquisitionRules {
        if (foodRisks == null) foodRisks = FoodRules.RISKS;
        if (explicitFood == null) explicitFood = Set.of();
        if (foodCategories == null) foodCategories = Map.of();
    }

    enum Route { PROXIMITY, ENVIRONMENT, MINING, FOOD, SPONTANEOUS }
    enum Trigger { BIOME, SWAMP, DIMENSION, COLD, TEMPERATE, HOT, RAIN, WATER, MINING }

    record Disease(int[] incubation, int duration, int[] stages, double[] severity, int immunity,
                   double spontaneous, double player, boolean presymptomatic, boolean respiratory,
                   double[] seasons, Map<String, Double> complications, boolean chronic, int relapseSeconds) {}
    record Mob(List<String> entities, Map<String, String> conditions) {}
    record Environment(Trigger trigger, List<String> locations, Map<String, Double> chances) {}
    record Food(List<String> items, double chance, boolean farmersDelight) {}
    record Gear(List<String> items, Set<Route> routes, Set<Trigger> triggers, boolean respiratory,
                double reduction, String slot) {
        boolean covers(Route route, Trigger trigger, boolean respiratoryCase) {
            return routes.contains(route) && (!respiratory || respiratoryCase)
                    && (triggers.isEmpty() || triggers.contains(trigger));
        }
    }

    private static final Gson GSON = new Gson();
    static final String FILE = "vitalis-acquisition.json";
    private static final java.util.regex.Pattern SELECTOR = java.util.regex.Pattern.compile(
            "#?(?:[a-z0-9_.-]+:)?[a-z0-9/._-]+");

    static AcquisitionRules parse(java.io.Reader reader) {
        var rules = GSON.fromJson(reader, AcquisitionRules.class);
        var retired = Set.of("covid", "flu1918", "conjunctivitis");
        rules.diseases.keySet().removeAll(retired);
        rules.diseases.values().forEach(rule -> rule.complications.keySet().removeAll(retired));
        rules.mobs.forEach(rule -> rule.conditions.keySet().removeAll(retired));
        rules.environment.forEach(rule -> rule.chances.keySet().removeAll(retired));
        return rules.validated();
    }

    static AcquisitionRules defaults() throws IOException {
        return BalanceMigration.read(BalanceMigration.resource(FILE), BalanceMigration.resource(FoodConfig.CATALOG), false);
    }

    AcquisitionRules upgradeSuit() throws IOException {
        var legacy = new Gear(List.of("vitalis:bio_suit"), Set.of(Route.ENVIRONMENT, Route.MINING),
                Set.of(), false, .95, "chest");
        if (!gear.contains(legacy) || gear.stream().anyMatch(rule -> rule.items.contains("vitalis:bio_boots")
                || rule.items.contains("vitalis:bio_leggings"))) return this;
        var updated = new java.util.ArrayList<>(gear);
        updated.remove(legacy);
        for (var piece : defaults().gear) {
            if (piece.items.stream().anyMatch(item -> item.startsWith("vitalis:bio_"))) updated.add(piece);
        }
        return new AcquisitionRules(diseases, mobs, environment, food, List.copyOf(updated), miningBlocks, rarity, foodCategories, foodRisks, explicitFood);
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
        foodCategories.forEach((id, category) -> {
            require(id.contains(":") && !id.startsWith("#") && SELECTOR.matcher(id).matches(), id);
            require(category != null && FoodRules.RISKS.containsKey(category), id);
        });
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
            require(SELECTOR.matcher(value).matches(), value);
        }
    }

    private static void probability(double value, String field) {
        require(Double.isFinite(value) && value >= 0 && value <= 1, field);
    }

    private static void require(boolean valid, String field) {
        if (!valid) throw new IllegalArgumentException(field);
    }
}

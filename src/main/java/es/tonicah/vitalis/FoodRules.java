package es.tonicah.vitalis;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

final class FoodRules {
    static final Map<String, Double> RISKS = Map.of("safe", 0d, "raw_fish", .02, "raw_meat", .04,
            "raw_poultry", .08, "contaminated_food", .5, "rotten_food", .8);

    record Match(String selector, double chance, String origin, boolean farmersDelight, int priority) {}

    static List<Match> ordered(AcquisitionRules rules) {
        List<AcquisitionRules.Food> defaults;
        try {
            defaults = AcquisitionRules.defaults().food();
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        var entries = new ArrayList<Match>();
        rules.foodCategories().forEach((id, category) ->
                entries.add(new Match(id, rules.foodRisks().get(category), "food_custom", false, 0)));
        for (int i = 0; i < rules.food().size(); i++) {
            var rule = rules.food().get(i);
            boolean custom = rules.explicitFood().contains(i) || !defaults.contains(rule);
            double chance = rule.chance();
            if (!custom) {
                String category = RISKS.entrySet().stream().filter(e -> e.getValue() == rule.chance())
                        .map(Map.Entry::getKey).findFirst().orElseThrow();
                chance = rules.foodRisks().get(category);
            }
            for (String value : rule.items()) {
                boolean tag = value.startsWith("#");
                boolean own = value.startsWith("#vitalis:");
                int priority = custom ? (tag ? 2 : 1) : !tag ? 3 : own ? 4 : 5;
                String origin = custom ? "food_custom" : rule.farmersDelight() ? "food_farmer"
                        : !tag ? "food_builtin" : own ? "food_local" : "food_common";
                entries.add(new Match(value, chance, origin, rule.farmersDelight(), priority));
            }
        }
        for (String category : List.of("safe", "rotten_food", "contaminated_food", "raw_poultry", "raw_fish", "raw_meat")) {
            entries.add(new Match("#vitalis:" + category, rules.foodRisks().get(category), "food_local", false, 4));
        }
        entries.sort(Comparator.comparingInt(Match::priority));
        return List.copyOf(entries);
    }

    static Match resolve(List<Match> entries, boolean farmersDelight, Predicate<String> matches) {
        for (var entry : entries) {
            if ((!entry.farmersDelight || farmersDelight) && matches.test(entry.selector)) return entry;
        }
        return null;
    }
}

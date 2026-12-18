package es.tonicah.vitalis;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

final class FoodConfig {
    static final String CATALOG = "migration/food-43.json";

    private static JsonArray catalog(JsonObject file) throws IOException {
        String profile = file.has("balanceProfile") ? file.get("balanceProfile").getAsString() : "2";
        String resource = switch (profile) {
            case "legacy" -> "migration/pre-balance.json";
            case "1" -> "migration/pre-food-balance.json";
            default -> CATALOG;
        };
        return BalanceMigration.resource(resource).getAsJsonArray("food");
    }

    static JsonObject simplify(JsonObject old) throws IOException {
        AcquisitionFiles.validateFood(old);
        require(!old.has("categories") && !old.has("customFoods") && !old.has("advancedRules")
                && !old.has("ruleOrder"), "mezcla de formatos");
        var result = BalanceMigration.resource(AcquisitionFiles.FOOD);
        if (old.has("foodCategories")) result.add("customFoods", old.get("foodCategories"));
        if (old.has("balanceProfile") && !"2".equals(old.get("balanceProfile").getAsString())) {
            result.add("balanceProfile", old.get("balanceProfile"));
        }
        var factory = catalog(old);
        var current = BalanceMigration.resource(CATALOG).getAsJsonArray("food");
        var advanced = new JsonArray();
        var order = new JsonArray();
        var standard = new JsonArray();
        for (int i = 0; i < factory.size(); i++) standard.add(i);
        for (var entry : old.getAsJsonArray("food")) {
            int index = factory.asList().indexOf(entry);
            if (index < 0 && current.contains(entry)) index = factory.size() + current.asList().indexOf(entry);
            order.add(index);
            if (index < 0) {
                advanced.add(entry);
                standard.add(-1);
            }
        }
        if (!advanced.isEmpty()) result.add("advancedRules", advanced);
        if (!order.equals(standard)) result.add("ruleOrder", order);
        return result;
    }

    static AcquisitionRules expand(JsonObject general, JsonObject file, boolean migrate) throws IOException {
        require(!file.has("foodCategories") && !file.has("food"), "mezcla de formatos");
        require(file.has("customFoods") && file.get("customFoods").isJsonObject(), "customFoods");
        require(file.has("categories") && file.get("categories").isJsonObject(), "categories");
        var risks = risks(file.getAsJsonObject("categories"));
        require(!file.has("balanceProfile") || file.get("balanceProfile").isJsonPrimitive(), "balanceProfile");
        var factory = catalog(file);
        var advanced = array(file, "advancedRules");
        var entries = new JsonArray();
        var explicit = new HashSet<Integer>();
        int used = 0;
        if (file.has("ruleOrder")) {
            var current = BalanceMigration.resource(CATALOG).getAsJsonArray("food");
            for (var value : array(file, "ruleOrder")) {
                require(value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), "ruleOrder");
                int index = value.getAsInt();
                require(index == value.getAsDouble() && index >= -1 && index < factory.size() + current.size(), "ruleOrder");
                if (index == -1) {
                    if (used < advanced.size()) {
                        explicit.add(entries.size());
                        entries.add(advanced.get(used++));
                    }
                } else if (index < factory.size()) entries.add(factory.get(index));
                else entries.add(current.get(index - factory.size()));
            }
        } else entries.addAll(factory);
        while (used < advanced.size()) {
            explicit.add(entries.size());
            entries.add(advanced.get(used++));
        }
        var food = new JsonObject();
        food.add("food", entries);
        food.add("foodCategories", file.get("customFoods"));
        if (file.has("balanceProfile")) food.add("balanceProfile", file.get("balanceProfile"));
        AcquisitionFiles.validateFood(food);
        var rules = BalanceMigration.read(general, food, migrate, explicit);
        return new AcquisitionRules(rules.diseases(), rules.mobs(), rules.environment(), rules.food(),
                rules.gear(), rules.miningBlocks(), rules.rarity(), rules.foodCategories(), risks, Set.copyOf(explicit));
    }

    private static Map<String, Double> risks(JsonObject categories) throws IOException {
        require(categories.keySet().equals(FoodRules.RISKS.keySet()), "categories");
        var values = new LinkedHashMap<String, Double>();
        for (var entry : categories.entrySet()) {
            String name = entry.getKey();
            JsonElement value = entry.getValue();
            require(value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber(), name);
            double risk = value.getAsDouble();
            require(risk >= 0 && risk <= 1 && (!name.equals("safe") || risk == 0), name);
            values.put(name, risk);
        }
        return Map.copyOf(values);
    }

    private static JsonArray array(JsonObject file, String name) throws IOException {
        if (!file.has(name)) return new JsonArray();
        require(file.get(name).isJsonArray(), name);
        return file.getAsJsonArray(name);
    }

    private static void require(boolean valid, String field) throws IOException {
        if (!valid) throw new IOException(AcquisitionFiles.FOOD + ": revisa " + field);
    }
}

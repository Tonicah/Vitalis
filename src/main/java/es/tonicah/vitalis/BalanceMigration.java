package es.tonicah.vitalis;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

final class BalanceMigration {
    static AcquisitionRules read(Reader reader, boolean migrate) throws IOException {
        var local = JsonParser.parseReader(reader).getAsJsonObject();
        var food = local.deepCopy();
        if (!food.has("balanceProfile")) food.addProperty("balanceProfile", "legacy");
        return read(local, food, migrate);
    }

    static AcquisitionRules read(JsonObject acquisition, JsonObject food, boolean migrate) throws IOException {
        return read(acquisition, food, migrate, java.util.Set.of());
    }

    static AcquisitionRules read(JsonObject acquisition, JsonObject food, boolean migrate,
                                 java.util.Set<Integer> explicit) throws IOException {
        var local = acquisition.deepCopy();
        local.add("food", food.getAsJsonArray("food").deepCopy());
        local.add("foodCategories", food.has("foodCategories") ? food.get("foodCategories") : new JsonObject());
        var original = parse(local);
        if (!migrate) return original;
        if (food.has("balanceProfile") && food.get("balanceProfile").isJsonPrimitive()) {
            String profile = food.get("balanceProfile").getAsString();
            if ("1".equals(profile) || "legacy".equals(profile)) {
                String prior = "1".equals(profile) ? "migration/pre-food-balance.json" : "migration/pre-balance.json";
                mergeFood(local, resource(prior), resource(FoodConfig.CATALOG), explicit);
            }
        }
        if (local.has("balanceProfile")) return parse(local);
        var old = resource("migration/pre-balance.json");
        var current = resource(AcquisitionRules.FILE);
        merge(local.getAsJsonObject("rarity"), old.getAsJsonObject("rarity"), current.getAsJsonObject("rarity"));
        for (String id : original.diseases().keySet()) {
            var disease = local.getAsJsonObject("diseases").getAsJsonObject(id);
            var prior = old.getAsJsonObject("diseases").getAsJsonObject(id);
            var next = current.getAsJsonObject("diseases").getAsJsonObject(id);
            if (disease.get("duration").equals(prior.get("duration"))
                    && original.diseases().get(id).incubation()[1] >= next.get("duration").getAsInt()) {
                prior.remove("duration");
            }
            merge(disease, prior, next);
        }
        for (var entry : local.getAsJsonArray("environment")) {
            var env = entry.getAsJsonObject();
            var prior = match(old, "environment", env, "trigger", "locations");
            var next = match(current, "environment", env, "trigger", "locations");
            if (prior != null && next != null) {
                merge(env.getAsJsonObject("chances"), prior.getAsJsonObject("chances"), next.getAsJsonObject("chances"));
            }
        }
        LogUtils.getLogger().info("Vitalis: perfil antiguo, valores de fábrica actualizados solo en memoria. Para conservarlos usa migrateLegacyBalance=false.");
        return parse(local);
    }

    private static void mergeFood(JsonObject local, JsonObject priorRules, JsonObject nextRules,
                                  java.util.Set<Integer> explicit) {
        var entries = local.getAsJsonArray("food");
        for (int i = 0; i < entries.size(); i++) {
            if (explicit.contains(i)) continue;
            var food = entries.get(i).getAsJsonObject();
            var prior = match(priorRules, "food", food, "items", "farmersDelight");
            var next = match(nextRules, "food", food, "items", "farmersDelight");
            if (prior != null && next != null) merge(food, prior, next);
        }
    }

    private static JsonObject match(JsonObject rules, String group, JsonObject local, String first, String second) {
        for (var entry : rules.getAsJsonArray(group)) {
            var candidate = entry.getAsJsonObject();
            if (candidate.get(first).equals(local.get(first)) && candidate.get(second).equals(local.get(second))) {
                return candidate;
            }
        }
        return null;
    }

    private static void merge(JsonObject local, JsonObject prior, JsonObject next) {
        for (var entry : prior.entrySet()) {
            String key = entry.getKey();
            if (entry.getValue().equals(local.get(key)) && !entry.getValue().equals(next.get(key))) {
                local.add(key, next.get(key));
            }
        }
    }

    private static AcquisitionRules parse(JsonObject rules) {
        return AcquisitionRules.parse(new StringReader(rules.toString()));
    }

    static JsonObject resource(String name) throws IOException {
        try (var reader = new InputStreamReader(Objects.requireNonNull(
                BalanceMigration.class.getResourceAsStream("/" + name)), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }
}

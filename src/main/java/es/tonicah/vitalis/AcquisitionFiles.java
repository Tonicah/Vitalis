package es.tonicah.vitalis;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class AcquisitionFiles {
    static final String FOOD = "vitalis-food.json";
    private static final Gson JSON = new GsonBuilder().serializeNulls().setPrettyPrinting().disableHtmlEscaping().create();

    static AcquisitionRules load(Path directory, boolean migrate) throws IOException {
        var general = directory.resolve(AcquisitionRules.FILE);
        var separate = directory.resolve(FOOD);
        boolean install = Files.notExists(general);
        boolean createFood = Files.notExists(separate);
        var acquisition = install ? BalanceMigration.resource(AcquisitionRules.FILE) : read(general);
        boolean combined = acquisition.has("food") || acquisition.has("foodCategories");
        var source = createFood ? extract(acquisition) : read(separate);
        boolean legacy = source.has("food") || source.has("foodCategories");
        var food = legacy ? FoodConfig.simplify(source) : source;
        boolean replaceFood = legacy && !createFood;
        acquisition.remove("food");
        acquisition.remove("foodCategories");
        var rules = FoodConfig.expand(acquisition, food, migrate).upgradeSuit();
        if (combined) backup(general);
        var original = replaceFood ? backup(separate) : null;
        boolean published = false;
        try {
            if (createFood || replaceFood) {
                publish(separate, food, replaceFood);
                published = true;
                verify(separate, food);
            }
            if (install || combined) publish(general, acquisition, combined);
        } catch (IOException | RuntimeException error) {
            if (published) {
                try {
                    if (original == null) Files.delete(separate);
                    else Files.move(original, separate, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException rollback) {
                    error.addSuppressed(rollback);
                }
            }
            throw error;
        }
        return rules;
    }

    private static Path backup(Path path) throws IOException {
        var backup = Files.createTempFile(path.getParent(), path.getFileName() + ".", ".bak");
        Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
        if (Files.mismatch(path, backup) != -1) throw new IOException("Copia incompleta: " + backup);
        LogUtils.getLogger().info("Vitalis: copia de configuración previa en {}", backup);
        return backup;
    }

    private static JsonObject extract(JsonObject general) throws IOException {
        if (!general.has("food") && !general.has("foodCategories")) return BalanceMigration.resource(FOOD);
        var food = BalanceMigration.resource(FoodConfig.CATALOG);
        if (general.has("food")) {
            food.add("food", general.get("food"));
            if (general.has("balanceProfile")) food.add("balanceProfile", general.get("balanceProfile"));
            else food.addProperty("balanceProfile", "legacy");
        }
        if (general.has("foodCategories")) food.add("foodCategories", general.get("foodCategories"));
        return food;
    }

    static void validateFood(JsonObject food) throws IOException {
        if (!food.has("food") || !food.get("food").isJsonArray()
                || food.has("foodCategories") && !food.get("foodCategories").isJsonObject()
                || food.has("balanceProfile") && !food.get("balanceProfile").isJsonPrimitive()) {
            throw new IOException(FOOD + ": revisa food, foodCategories y balanceProfile");
        }
        int index = 0;
        for (var entry : food.getAsJsonArray("food")) {
            var rule = entry.getAsJsonObject();
            if (!rule.has("items") || !rule.get("items").isJsonArray()
                    || !rule.has("chance") || !rule.getAsJsonPrimitive("chance").isNumber()
                    || rule.has("farmersDelight") && !rule.getAsJsonPrimitive("farmersDelight").isBoolean()) {
                throw new IOException(FOOD + ": revisa food[" + index + "]");
            }
            for (var item : rule.getAsJsonArray("items")) {
                if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                    throw new IOException(FOOD + ": revisa food[" + index + "].items");
                }
            }
            index++;
        }
    }

    private static JsonObject read(Path path) throws IOException {
        try (var reader = new JsonReader(Files.newBufferedReader(path))) {
            var json = JSON.getAdapter(JsonElement.class).read(reader).getAsJsonObject();
            if (reader.peek() != JsonToken.END_DOCUMENT) throw new IOException("Contenido adicional");
            return json;
        } catch (IOException | RuntimeException error) {
            throw new IOException("JSON inválido: " + path, error);
        }
    }

    private static void verify(Path path, JsonObject expected) throws IOException {
        if (!read(path).equals(expected)) throw new IOException("Escritura incompleta: " + path);
    }

    private static void publish(Path path, JsonObject data, boolean replace) throws IOException {
        var temp = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
        try {
            Files.writeString(temp, JSON.toJson(data) + "\n");
            verify(temp, data);
            if (replace) Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            else Files.move(temp, path);
        } catch (IOException | RuntimeException error) {
            Files.deleteIfExists(temp);
            throw error;
        }
    }
}

package es.tonicah.vitalis;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;

record Clothing(double maxProtection, Map<String, Profile> items, Map<String, Profile> tags,
                List<AcquisitionRules.Gear> legacy) {
    static final String FILE = "vitalis-clothing.json";
    static final List<String> FACTORS = List.of("heat", "cold", "rain", "water", "insects", "swamp",
            "respiratory", "mining", "sculk", "end");
    private static final Gson JSON = new Gson();
    record Profile(Map<String, Double> protection, boolean wearOnPrevention) {
        double reduction(Set<String> factors) {
            double best = 0;
            for (String factor : factors) best = Math.max(best, protection.getOrDefault(factor, 0.0));
            return best / 100;
        }
    }

    Profile resolve(String id, Predicate<String> matches) {
        var exact = items.get(id);
        if (exact != null) return exact;
        for (var entry : tags.entrySet()) if (matches.test(entry.getKey())) return entry.getValue();
        return null;
    }

    static Set<String> factors(String id, AcquisitionRules.Route route, AcquisitionRules.Trigger trigger,
                               boolean respiratory, boolean inWater) {
        if (route == AcquisitionRules.Route.MINING) return Set.of("mining");
        if (route == AcquisitionRules.Route.PROXIMITY) {
            return respiratory && !id.equals("malaria") ? Set.of("respiratory") : Set.of();
        }
        if (route != AcquisitionRules.Route.ENVIRONMENT || trigger == null) return Set.of();
        if (id.equals("malaria")) return Set.of("insects");
        if (id.equals("swamp")) return inWater ? Set.of("swamp", "water") : Set.of("swamp");
        if (id.equals("sculk") || id.equals("end")) return Set.of(id);
        var factors = new java.util.LinkedHashSet<String>();
        switch (trigger) {
            case HOT -> factors.add("heat");
            case COLD -> factors.add("cold");
            case RAIN -> factors.add("rain");
            case WATER -> factors.add("water");
            default -> {}
        }
        if (respiratory) factors.add("respiratory");
        return factors;
    }

    double remaining(double product) {
        return Math.max(1 - maxProtection / 100, product);
    }

    static Clothing load(AcquisitionRules rules) {
        try {
            var data = load(FMLPaths.CONFIGDIR.get().resolve(FILE), rules.gear(), AcquisitionRules.defaults().gear());
            var registry = net.minecraft.core.registries.BuiltInRegistries.ITEM;
            for (String id : data.items.keySet()) {
                if (!registry.containsKey(ResourceLocation.parse(id))) LogUtils.getLogger().warn("Vitalis: {} item {}", FILE, id);
            }
            for (String id : data.tags.keySet()) {
                var tag = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, ResourceLocation.parse(id));
                if (registry.getTag(tag).isEmpty()) LogUtils.getLogger().warn("Vitalis: {} tag {}", FILE, id);
            }
            return data;
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().warn("Vitalis: {}: {}", FILE, error.getMessage());
            return new Clothing(95, Map.of(), Map.of(), rules.gear());
        }
    }

    static Clothing load(Path path, List<AcquisitionRules.Gear> gear, List<AcquisitionRules.Gear> defaults)
            throws IOException {
        var root = BalanceMigration.resource(FILE);
        var legacy = new ArrayList<>(gear);
        for (String section : List.of("clothing", "customEquipment")) {
            var presets = root.getAsJsonObject(section);
            for (String key : List.copyOf(presets.keySet())) {
                String id = equipmentId(section, key);
                var original = defaults.stream().filter(g -> g.items().contains(id)).toList();
                var installed = gear.stream().filter(g -> g.items().contains(id)).toList();
                if (!installed.equals(original)) presets.remove(key);
                else legacy.removeAll(original);
            }
        }
        if (Files.notExists(path)) {
            var data = parse(root, legacy);
            AcquisitionFiles.publish(path, root, false);
            return data;
        }
        try {
            root = AcquisitionFiles.read(path);
        } catch (IOException error) {
            LogUtils.getLogger().warn("Vitalis: {}: {}", FILE, error.getMessage());
            return parse(root, legacy);
        }
        var data = parse(root, legacy);
        if (root.has("items") || root.has("tags")) {
            try {
                var converted = simplify(root, data);
                if (!parse(converted, legacy).equals(data)) throw new IOException("Perfiles diferentes");
                AcquisitionFiles.backup(path);
                AcquisitionFiles.publish(path, converted, true);
            } catch (IOException | RuntimeException error) {
                LogUtils.getLogger().warn("Vitalis: se mantiene {} sin convertir: {}", path, error.getMessage());
            }
        }
        return data;
    }

    private static JsonObject simplify(JsonObject root, Clothing data) throws IOException {
        if (!Set.of("maxProtection", "items", "tags").containsAll(root.keySet())
                || root.has("maxProtection") && percentage(root, "maxProtection") != data.maxProtection) {
            throw new IOException("Formato mixto o límite inválido");
        }
        var result = new JsonObject();
        result.addProperty("maxProtection", data.maxProtection);
        var clothing = new JsonObject();
        var equipment = new JsonObject();
        var tags = new JsonObject();
        for (String section : List.of("items", "tags")) {
            if (!root.has(section)) continue;
            var profiles = section.equals("items") ? data.items : data.tags;
            for (var entry : root.getAsJsonObject(section).entrySet()) {
                String id = entry.getKey();
                var profile = profiles.get(id);
                var value = entry.getValue().getAsJsonObject();
                if (profile == null || !Set.of("protection", "wearOnPrevention").containsAll(value.keySet())) {
                    throw new IOException("Perfil no convertible: " + id);
                }
                var factors = value.getAsJsonObject("protection").deepCopy();
                boolean garment = section.equals("items") && Garment.find(id) != null;
                if (profile.wearOnPrevention != garment) factors.addProperty("wearOnPrevention", profile.wearOnPrevention);
                if (garment) clothing.add(Garment.find(id).id, factors);
                else if (section.equals("items")) equipment.add(id, factors);
                else tags.add(id, factors);
            }
        }
        result.add("clothing", clothing);
        result.add("customEquipment", equipment);
        result.add("customTags", tags);
        return result;
    }

    private static String equipmentId(String section, String key) {
        return section.equals("clothing") && !key.contains(":") ? "vitalis:" + key : key;
    }

    static Clothing parse(JsonObject root, List<AcquisitionRules.Gear> legacy) {
        double cap = 95;
        if (root.has("maxProtection")) {
            try {
                double value = percentage(root, "maxProtection");
                if (value >= 100) throw new IllegalArgumentException();
                cap = value;
            } catch (RuntimeException error) {
                LogUtils.getLogger().warn("Vitalis: {} maxProtection [0,100), 95", FILE);
            }
        }
        var items = profiles(root, "items");
        items.putAll(profiles(root, "clothing"));
        items.putAll(profiles(root, "customEquipment"));
        var tags = profiles(root, "tags");
        tags.putAll(profiles(root, "customTags"));
        return new Clothing(cap, items, tags, legacy);
    }

    private static double percentage(JsonObject json, String key) {
        var number = json.getAsJsonPrimitive(key);
        if (!number.isNumber()) throw new IllegalArgumentException(key);
        double value = number.getAsDouble();
        if (!(value >= 0 && value <= 100)) throw new IllegalArgumentException(key);
        return value;
    }

    private static Map<String, Profile> profiles(JsonObject root, String field) {
        var result = new TreeMap<String, Profile>();
        if (!root.has(field)) return result;
        if (!root.get(field).isJsonObject()) {
            LogUtils.getLogger().warn("Vitalis: {} {}", FILE, field);
            return result;
        }
        var entries = root.getAsJsonObject(field);
        boolean nested = field.equals("items") || field.equals("tags");
        for (String keyId : entries.keySet()) {
            String id = equipmentId(field, keyId);
            try {
                if (!id.contains(":") || ResourceLocation.tryParse(id) == null) throw new IllegalArgumentException(id);
                var value = entries.getAsJsonObject(keyId);
                var protection = nested ? value.getAsJsonObject("protection") : value;
                var factors = new LinkedHashMap<String, Double>();
                for (String key : protection.keySet()) {
                    if (!nested && key.equals("wearOnPrevention")) continue;
                    if (!FACTORS.contains(key)) throw new IllegalArgumentException(key);
                    factors.put(key, percentage(protection, key));
                }
                boolean wear = field.equals("clothing") || field.equals("items") && Garment.find(id) != null;
                if (value.has("wearOnPrevention")) {
                    var toggle = value.getAsJsonPrimitive("wearOnPrevention");
                    if (!toggle.isBoolean()) throw new IllegalArgumentException("wearOnPrevention");
                    wear = toggle.getAsBoolean();
                }
                result.put(id, new Profile(factors, wear));
            } catch (RuntimeException error) {
                LogUtils.getLogger().warn("Vitalis: {} {} {}: {}", FILE, field, id, error.getMessage());
            }
        }
        return result;
    }

    String encode() {
        return JSON.toJson(this);
    }

    static Clothing decode(String data) {
        return JSON.fromJson(data, Clothing.class);
    }
}

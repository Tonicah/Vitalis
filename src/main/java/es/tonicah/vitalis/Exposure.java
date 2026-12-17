package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import es.tonicah.vitalis.AcquisitionRules.Route;
import es.tonicah.vitalis.AcquisitionRules.Trigger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

final class Exposure {
    private static final Condition[] CONDITIONS = Condition.values();

    private record Candidate(Condition condition, double chance, Trigger trigger, double base) {
        Candidate(Condition condition, double chance, Trigger trigger) {
            this(condition, chance, trigger, chance);
        }
    }
    record Protection(ItemStack stack, EquipmentSlot slot, double reduction) {}
    private record Source(List<Candidate> options) {}
    private record Selector(ResourceLocation id, boolean tag) {
        <T> boolean matches(ResourceKey<? extends net.minecraft.core.Registry<T>> registry, Holder<T> value) {
            return tag ? value.is(TagKey.create(registry, id)) : value.is(id);
        }
    }

    private final AcquisitionRules rules;
    private final OptionalExposureMods mods;
    private final boolean hasFarmerRules;
    private final Map<String, Selector> selectors = new HashMap<>();

    Exposure(AcquisitionRules rules, OptionalExposureMods mods) {
        this.rules = rules;
        this.mods = mods;
        hasFarmerRules = rules.food().stream().anyMatch(AcquisitionRules.Food::farmersDelight);
        for (var entry : rules.mobs()) prepare(entry.entities());
        for (var entry : rules.environment()) prepare(entry.locations());
        for (var entry : rules.food()) prepare(entry.items());
        for (var entry : rules.gear()) prepare(entry.items());
        prepare(rules.miningBlocks());
    }

    private void prepare(List<String> values) {
        for (String value : values) {
            boolean tag = value.startsWith("#");
            selectors.putIfAbsent(value, new Selector(ResourceLocation.parse(tag ? value.substring(1) : value), tag));
        }
    }

    private <T> boolean matches(List<String> values, ResourceKey<? extends net.minecraft.core.Registry<T>> registry,
                                Holder<T> holder) {
        for (String value : values) {
            if (selectors.get(value).matches(registry, holder)) return true;
        }
        return false;
    }

    boolean miningBlock(Holder<net.minecraft.world.level.block.Block> block) {
        return matches(rules.miningBlocks(), Registries.BLOCK, block);
    }

    private boolean matchesItem(List<String> items, ItemStack stack) {
        return !stack.isEmpty() && matches(items, Registries.ITEM, stack.getItemHolder());
    }

    void proximity(ServerPlayer player, CompoundTag data, DebugMonitor.Session debug) {
        boolean mobs = AcquisitionConfig.MOBS.get();
        boolean players = AcquisitionConfig.PLAYERS.get();
        if (!mobs && !players) {
            if (debug != null) debug.skip(label("nearby_off"));
            return;
        }
        double radius = AcquisitionConfig.RADIUS.get();
        if (radius == 0) {
            if (debug != null) debug.skip(label("radius_zero"));
            return;
        }
        var area = AABB.ofSize(player.position(), 2 * radius, 2 * radius, 2 * radius);
        var nearby = player.serverLevel().getEntities(player, area, entity -> entity.isAlive()
                && entity.distanceToSqr(player) <= radius * radius
                && (entity instanceof ServerPlayer ? players && !entity.isSpectator() : mobs));
        var distances = debug == null ? null : new java.util.TreeMap<String, java.util.DoubleSummaryStatistics>();
        String selectedSource = null;
        int compatible = 0;
        Source chosen = null;
        var random = player.getRandom();
        var mobSources = new HashMap<net.minecraft.world.entity.EntityType<?>, Source>();
        for (var entity : nearby) {
            Source source;
            if (entity instanceof ServerPlayer other) {
                var infection = NaturalCases.read(other);
                var options = new ArrayList<Candidate>();
                for (Condition condition : CONDITIONS) {
                    var disease = rules.disease(condition);
                    if (NaturalCases.contagious(infection, condition, disease)) {
                        options.add(new Candidate(condition, disease.player(), null));
                    }
                }
                source = new Source(options);
            } else {
                source = mobSources.computeIfAbsent(entity.getType(), this::mobSource);
            }
            if (source.options.isEmpty()) continue;
            compatible++;
            boolean selected = random.nextInt(compatible) == 0;
            if (selected) chosen = source;
            if (debug != null) {
                String type = entity instanceof ServerPlayer ? label("carrier")
                        : BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
                double distance = entity.distanceTo(player);
                distances.computeIfAbsent(type, key -> new java.util.DoubleSummaryStatistics()).accept(distance);
                if (selected) selectedSource = type + " " + DebugText.number(distance) + " m";
            }
        }
        if (debug != null) {
            var summary = new StringBuilder(label("radius") + ": ").append(DebugText.number(radius)).append("\n" + label("compatible") + ": ").append(compatible)
                    .append("/").append(nearby.size());
            distances.forEach((type, stats) -> {
                if (summary.length() < 500) summary.append("\n").append(stats.getCount()).append("× ").append(type)
                        .append(" ").append(DebugText.number(stats.getMin())).append("–")
                        .append(DebugText.number(stats.getMax())).append(" m");
            });
            if (selectedSource != null) summary.append("\n" + label("source") + ": ").append(selectedSource);
            debug.context(summary.toString());
        }
        if (chosen == null) {
            if (debug != null) debug.skip(label("no_sources"));
            return;
        }
        var eligible = chosen.options.stream().filter(option -> NaturalCases.eligible(data, option.condition, false)).toList();
        if (eligible.isEmpty()) {
            if (debug != null) debug.skip(chosen.options.stream().map(c -> excluded(data, c.condition)).toList().toString());
            return;
        }
        var candidate = eligible.get(random.nextInt(eligible.size()));
        double density = AcquisitionConfig.DENSITY.get(AcquisitionRoll.density(compatible)).get();
        evaluate(player, data, Route.PROXIMITY, List.of(candidate), density, debug);
    }

    private Source mobSource(net.minecraft.world.entity.EntityType<?> type) {
        var holder = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type);
        var options = new ArrayList<Candidate>();
        for (Condition condition : CONDITIONS) {
            double chance = 0;
            for (var rule : rules.mobs()) {
                String rarity = rule.conditions().get(condition.id);
                if (rarity != null && matches(rule.entities(), Registries.ENTITY_TYPE, holder)) {
                    chance = Math.max(chance, rules.rarity().get(rarity));
                }
            }
            if (chance > 0) options.add(new Candidate(condition, chance, null));
        }
        return new Source(options);
    }

    void environment(ServerPlayer player, CompoundTag data, int blocks, DebugMonitor.Session debug) {
        if (!AcquisitionConfig.ENVIRONMENT.get() && !AcquisitionConfig.MINING.get()) {
            if (debug != null) debug.skip(label("environment_off"));
            return;
        }
        var level = player.serverLevel();
        var position = player.blockPosition();
        var biome = level.getBiome(position);
        float temperature = biome.value().getBaseTemperature();
        boolean mining = AcquisitionConfig.MINING.get() && !level.canSeeSky(position);
        double miningFactor = mining ? AcquisitionConfig.DEPTH.get(AcquisitionRoll.depth(position.getY())).get()
                * AcquisitionConfig.ACTIVITY.get(AcquisitionRoll.activity(blocks)).get() : 0;
        boolean rain = level.isRainingAt(position);
        boolean water = player.isUnderWater();
        var dimension = level.dimension().location();
        if (debug != null) {
            debug.miningSample = mining ? "×" + DebugText.number(miningFactor) : label("na") + " · " + label("sky");
            debug.context(label("biome") + ": " + biome.unwrapKey().map(key -> key.location().toString()).orElse(label("na"))
                    + "\n" + label("rain") + ": " + (rain ? label("yes") : label("no")) + "\n" + label("submerged") + ": " + (water ? label("yes") : label("no"))
                    + "\nY: " + position.getY() + "\n" + label("blocks") + ": " + blocks + "\n" + label("block") + ": " + debug.block
                    + "\n" + label("mining") + " ×" + DebugText.number(miningFactor));
        }
        var candidates = new ArrayList<Candidate>();
        for (var rule : rules.environment()) {
            double scale;
            if (rule.trigger() == Trigger.MINING) {
                if (miningFactor == 0) continue;
                scale = miningFactor;
            } else {
                if (!AcquisitionConfig.ENVIRONMENT.get()) continue;
                boolean applies = switch (rule.trigger()) {
                    case BIOME, SWAMP -> matches(rule.locations(), Registries.BIOME, biome);
                    case DIMENSION -> rule.locations().stream().anyMatch(id -> selectors.get(id).id.equals(dimension));
                    case COLD -> temperature < .15f && level.dimensionType().hasSkyLight();
                    case TEMPERATE -> temperature >= .15f && temperature < 1f && level.dimensionType().hasSkyLight();
                    case HOT -> temperature >= 1f && level.dimensionType().hasSkyLight();
                    case RAIN -> rain;
                    case WATER -> water;
                    case MINING -> false;
                };
                if (!applies) continue;
                if (!rule.locations().isEmpty() && rule.trigger() != Trigger.BIOME
                        && rule.trigger() != Trigger.SWAMP && rule.trigger() != Trigger.DIMENSION
                        && !matches(rule.locations(), Registries.BIOME, biome)) continue;
                scale = 1;
            }
            for (Condition condition : CONDITIONS) {
                if (condition == Condition.ASTHMA && rule.trigger() == Trigger.MINING
                        && !data.getCompound("relapses").contains(condition.id)) continue;
                double chance = rule.chances().getOrDefault(condition.id, 0.0) * scale;
                if (chance > 0) candidates.add(new Candidate(condition, chance, rule.trigger(), rule.chances().get(condition.id)));
            }
        }
        evaluate(player, data, Route.ENVIRONMENT, candidates, 1, debug);
    }

    void spontaneous(ServerPlayer player, CompoundTag data, DebugMonitor.Session debug) {
        if (!AcquisitionConfig.SPONTANEOUS.get()) {
            if (debug != null) debug.skip(label("disabled"));
            return;
        }
        long age = data.getLong("age");
        var candidates = new ArrayList<Candidate>();
        var relapses = data.getCompound("relapses");
        for (Condition condition : CONDITIONS) {
            double chance = rules.disease(condition).spontaneous();
            if (relapses.contains(condition.id) && age < relapses.getLong(condition.id)) continue;
            if (condition == Condition.MIGRAINE && age < data.getLong("restedUntil")) {
                chance *= AcquisitionConfig.RESTED_MIGRAINE.get();
            }
            if (chance > 0) candidates.add(new Candidate(condition, chance, null, rules.disease(condition).spontaneous()));
        }
        evaluate(player, data, Route.SPONTANEOUS, candidates, 1, debug);
    }

    void food(ServerPlayer player, CompoundTag data, ItemStack stack, DebugMonitor.Session debug) {
        if (debug != null) debug.context(DebugMonitor.item(stack));
        if (!AcquisitionConfig.FOOD.get()) {
            if (debug != null) debug.skip(label("disabled"));
            return;
        }
        for (boolean tags : new boolean[]{false, true}) {
            for (var rule : rules.food()) {
                if (rule.farmersDelight() && (!mods.farmersDelight || !AcquisitionConfig.FARMERS_DELIGHT.get())) continue;
                for (String value : rule.items()) {
                    var selector = selectors.get(value);
                    if (selector.tag != tags || !selector.matches(Registries.ITEM, stack.getItemHolder())) continue;
                    if (debug != null) debug.context(label("item") + ": " + DebugMonitor.item(stack) + "\n" + label("rule") + ": " + value
                            + (rule.farmersDelight() ? " Farmer's Delight" : ""));
                    if (rule.chance() == 0) {
                        if (debug != null) debug.skip(label("zero"));
                        return;
                    }
                    evaluate(player, data, Route.FOOD,
                            List.of(new Candidate(Condition.GASTROENTERITIS, rule.chance(), null)), 1, debug);
                    return;
                }
            }
        }
        if (debug != null) debug.skip(label("no_rule"));
    }

    private String excluded(CompoundTag data, Condition condition) {
        return DebugText.disease(condition.id) + (NaturalCases.hasCurrentCase(data, condition) ? " " + label("already")
                : !AcquisitionConfig.REINFECTION.get() && data.getCompound("history").contains(condition.id)
                ? " " + label("reinfection_off") : " " + label("immunity"));
    }

    private String coverage(ItemStack stack, AcquisitionRules.Gear rule) {
        return label("piece") + ": " + DebugMonitor.item(stack) + "\n" + label("slot") + ": " + rule.slot()
                + "\n" + label("reduction") + ": " + DebugText.percent(rule.reduction())
                + "\n" + label("routes") + ": " + rule.routes() + (rule.respiratory() ? "\n" + label("respiratory") : "")
                + (rule.triggers().isEmpty() ? "" : "\n" + label("triggers") + ": " + rule.triggers());
    }

    String gear(ServerPlayer player) {
        var items = new java.util.LinkedHashSet<String>();
        for (var rule : rules.gear()) {
            if (rule.slot().equals("curios")) continue;
            var stack = player.getItemBySlot(EquipmentSlot.byName(rule.slot()));
            if (matchesItem(rule.items(), stack)) items.add(coverage(stack, rule));
        }
        for (var stack : mods.curios(player, item -> rules.gear().stream().anyMatch(
                rule -> rule.slot().equals("curios") && matchesItem(rule.items(), item)))) {
            for (var rule : rules.gear()) {
                if (rule.slot().equals("curios") && matchesItem(rule.items(), stack)) items.add(coverage(stack, rule));
            }
        }
        return items.isEmpty() ? label("no_match") : String.join("\n", items);
    }

    private void evaluate(ServerPlayer player, CompoundTag data, Route route, List<Candidate> candidates, double scale,
                          DebugMonitor.Session debug) {
        boolean food = route == Route.FOOD;
        if (candidates.isEmpty() || !NaturalCases.hasSpace(data, food)) {
            if (debug != null) debug.skip(candidates.isEmpty() ? label("no_candidates") : label("case_limit"));
            return;
        }
        double multiplier = scale * AcquisitionConfig.GLOBAL.get();
        if (multiplier == 0) {
            if (debug != null) debug.skip(label("zero"));
            return;
        }
        int season = mods.season(player.serverLevel(), player.serverLevel().getBiome(player.blockPosition()));
        if (debug != null) debug.season(seasonName(season));
        var trace = debug == null ? null : new StringBuilder(label("global") + " ×").append(DebugText.number(AcquisitionConfig.GLOBAL.get()));
        if (debug != null && route == Route.PROXIMITY) trace.append("\n" + label("density") + " ×").append(DebugText.number(scale));
        var originals = debug == null ? null : new Candidate[CONDITIONS.length];
        var sources = debug == null ? null : new Candidate[CONDITIONS.length];
        var baseline = new double[CONDITIONS.length];
        var reduced = new double[CONDITIONS.length];
        var protections = new HashMap<Condition, List<Protection>>();
        var curios = route == Route.PROXIMITY || route == Route.ENVIRONMENT
                ? mods.curios(player, stack -> rules.gear().stream().anyMatch(
                    gear -> gear.slot().equals("curios") && matchesItem(gear.items(), stack))) : List.<ItemStack>of();
        for (var candidate : candidates) {
            Condition condition = candidate.condition;
            if (!NaturalCases.eligible(data, condition, food)) {
                if (debug != null) trace.append("\n").append(excluded(data, condition));
                continue;
            }
            int index = condition.ordinal();
            var disease = rules.disease(condition);
            double raw = candidate.chance * multiplier * (season < 0 ? 1 : disease.seasons()[season]);
            if (raw <= 0) {
                if (debug != null) trace.append("\n").append(DebugText.disease(condition.id)).append(" " + label("weight_zero"));
                continue;
            }
            Route actualRoute = candidate.trigger == Trigger.MINING ? Route.MINING : route;
            var worn = equipment(player, actualRoute, candidate.trigger, disease.respiratory(), curios);
            double risk = protectedRisk(raw, worn);
            if (debug != null && raw > baseline[index]) originals[index] = candidate;
            baseline[index] = Math.max(baseline[index], raw);
            if (risk >= reduced[index]) {
                if (debug != null) sources[index] = candidate;
                reduced[index] = risk;
                protections.put(condition, worn);
            }
        }
        double total = java.util.Arrays.stream(baseline).sum();
        if (total == 0) {
            if (debug != null) debug.skip(trace + " · " + label("no_weight"));
            return;
        }
        double draw = player.getRandom().nextDouble();
        var outcome = AcquisitionRoll.protectedOutcome(draw, baseline, reduced);
        Condition chosen = outcome.index() < 0 ? null : CONDITIONS[outcome.index()];
        boolean eligible = chosen != null && !outcome.prevented() && NaturalCases.eligible(data, chosen, food);
        boolean testBlocked = eligible && testImmunityBlocks(data, outcome);
        boolean started = false;
        if (eligible && !testBlocked) {
            NaturalCases.start(player, data, chosen, rules.disease(chosen), food);
            started = true;
        }
        if (debug != null) {
            double divisor = Math.max(1, total);
            double effective = java.util.Arrays.stream(reduced).sum() / divisor;
            double cursor = 0;
            for (int i = 0; i < sources.length; i++) {
                var source = sources[i];
                if (source == null) continue;
                var original = originals[i];
                trace.append("\n# " + label("candidate") + ": ").append(DebugText.disease(source.condition.id)).append("\n" + label("base") + ": ");
                describe(trace, original);
                if (source != original) {
                    trace.append("\n" + label("maximum") + ": ");
                    describe(trace, source);
                }
                if (season >= 0) trace.append("\n" + label("season") + " ×").append(DebugText.number(rules.disease(source.condition).seasons()[season]));
                trace.append("\n" + label("without") + ": ").append(DebugText.percent(baseline[i] / divisor))
                        .append("\n" + label("with") + ": ").append(DebugText.percent(reduced[i] / divisor))
                        .append(DebugText.interval(cursor / divisor, (cursor + baseline[i]) / divisor,
                                (cursor + reduced[i]) / divisor, draw));
                cursor += baseline[i];
                trace.append("\n" + label("net") + ": ").append(DebugText.percent(1 - reduced[i] / baseline[i]));
                for (var protection : protections.get(source.condition)) {
                    trace.append("\n").append(DebugMonitor.item(protection.stack))
                            .append(" −").append(DebugText.percent(protection.reduction));
                }
            }
            if (chosen != null && sources[chosen.ordinal()].trigger != null) {
                debug.contextFactor(sources[chosen.ordinal()].trigger.name());
            }
            debug.result(total / divisor, effective, draw, chosen, outcome.prevented(), trace.toString(), rules,
                    started ? data.getCompound("cases").getCompound(chosen.id) : null, testBlocked);
        }
        for (var protection : wearTargets(outcome, protections)) {
            if (protection.slot != null) protection.stack.hurtAndBreak(1, player, protection.slot);
            else protection.stack.hurtAndBreak(1, player.serverLevel(), player, item -> {});
        }
    }

    static boolean testImmunityBlocks(CompoundTag data, AcquisitionRoll.Outcome outcome) {
        return data.getBoolean("testImmunity") && outcome.index() >= 0 && !outcome.prevented();
    }

    static List<Protection> wearTargets(AcquisitionRoll.Outcome outcome, Map<Condition, List<Protection>> protections) {
        return outcome.prevented() ? protections.getOrDefault(CONDITIONS[outcome.index()], List.of()) : List.of();
    }

    static double protectedRisk(double risk, List<Protection> worn) {
        for (var protection : worn) risk *= 1 - protection.reduction;
        return risk;
    }

    private void describe(StringBuilder trace, Candidate source) {
        if (source.trigger != null) trace.append(source.trigger).append(" ");
        trace.append(DebugText.percent(source.base));
        if (source.base != source.chance) trace.append("\n" + label("factor") + " ×").append(DebugText.number(source.chance / source.base));
    }

    String integrations(ServerPlayer player) {
        var level = player.serverLevel();
        return "Serene Seasons: " + mods.seasonStatus(level, level.getBiome(player.blockPosition()))
                + "\nFarmer's Delight: " + DebugText.integration(mods.farmersDelight,
                        AcquisitionConfig.FARMERS_DELIGHT.get(), hasFarmerRules,
                        label("food_rules"));
    }

    static String seasonName(int season) {
        return switch (season) {
            case 0 -> label("spring");
            case 1 -> label("summer");
            case 2 -> label("autumn");
            case 3 -> label("winter");
            default -> label("na");
        };
    }

    private List<Protection> equipment(ServerPlayer player, Route route, Trigger trigger, boolean respiratory,
                                         List<ItemStack> curios) {
        var worn = new ArrayList<Protection>();
        for (var rule : rules.gear()) {
            if (!rule.covers(route, trigger, respiratory)) continue;
            if (rule.slot().equals("curios")) {
                for (var stack : curios) addProtection(worn, rule, stack, null);
                continue;
            }
            EquipmentSlot slot = EquipmentSlot.byName(rule.slot());
            addProtection(worn, rule, player.getItemBySlot(slot), slot);
        }
        return worn;
    }

    private void addProtection(List<Protection> worn, AcquisitionRules.Gear rule, ItemStack stack, EquipmentSlot slot) {
        if (rule.reduction() == 0 || !matchesItem(rule.items(), stack)) return;
        for (int i = 0; i < worn.size(); i++) {
            var previous = worn.get(i);
            if (previous.stack == stack) {
                if (rule.reduction() > previous.reduction) worn.set(i, new Protection(stack, slot, rule.reduction()));
                return;
            }
        }
        worn.add(new Protection(stack, slot, rule.reduction()));
    }
}

package es.tonicah.vitalis;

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

    private record Candidate(Condition condition, double chance, Trigger trigger) {}
    private record Protection(ItemStack stack, EquipmentSlot slot, double reduction) {}
    private record Source(List<Candidate> options) {}
    private record Selector(ResourceLocation id, boolean tag) {
        <T> boolean matches(ResourceKey<? extends net.minecraft.core.Registry<T>> registry, Holder<T> value) {
            return tag ? value.is(TagKey.create(registry, id)) : value.is(id);
        }
    }

    private final AcquisitionRules rules;
    private final OptionalExposureMods mods;
    private final Map<String, Selector> selectors = new HashMap<>();

    Exposure(AcquisitionRules rules, OptionalExposureMods mods) {
        this.rules = rules;
        this.mods = mods;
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

    void proximity(ServerPlayer player, CompoundTag data) {
        boolean mobs = AcquisitionConfig.MOBS.get();
        boolean players = AcquisitionConfig.PLAYERS.get();
        if (!mobs && !players) return;
        double radius = AcquisitionConfig.RADIUS.get();
        if (radius == 0) return;
        var area = AABB.ofSize(player.position(), 2 * radius, 2 * radius, 2 * radius);
        var nearby = player.serverLevel().getEntities(player, area, entity -> entity.isAlive()
                && entity.distanceToSqr(player) <= radius * radius
                && (entity instanceof ServerPlayer ? players && !entity.isSpectator() : mobs));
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
            if (random.nextInt(compatible) == 0) chosen = source;
        }
        if (chosen == null) return;
        var eligible = chosen.options.stream().filter(option -> NaturalCases.eligible(data, option.condition)).toList();
        if (eligible.isEmpty()) return;
        var candidate = eligible.get(random.nextInt(eligible.size()));
        double density = AcquisitionConfig.DENSITY.get(AcquisitionRoll.density(compatible)).get();
        evaluate(player, data, Route.PROXIMITY, List.of(candidate), density);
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

    void environment(ServerPlayer player, CompoundTag data, int blocks) {
        if (!AcquisitionConfig.ENVIRONMENT.get() && !AcquisitionConfig.MINING.get()) return;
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
                if (chance > 0) candidates.add(new Candidate(condition, chance, rule.trigger()));
            }
        }
        evaluate(player, data, Route.ENVIRONMENT, candidates, 1);
    }

    void spontaneous(ServerPlayer player, CompoundTag data) {
        if (!AcquisitionConfig.SPONTANEOUS.get()) return;
        long age = data.getLong("age");
        var candidates = new ArrayList<Candidate>();
        var relapses = data.getCompound("relapses");
        for (Condition condition : CONDITIONS) {
            double chance = rules.disease(condition).spontaneous();
            if (relapses.contains(condition.id) && age < relapses.getLong(condition.id)) continue;
            if (condition == Condition.MIGRAINE && age < data.getLong("restedUntil")) {
                chance *= AcquisitionConfig.RESTED_MIGRAINE.get();
            }
            if (chance > 0) candidates.add(new Candidate(condition, chance, null));
        }
        evaluate(player, data, Route.SPONTANEOUS, candidates, 1);
    }

    void food(ServerPlayer player, CompoundTag data, ItemStack stack) {
        if (!AcquisitionConfig.FOOD.get()) return;
        for (boolean tags : new boolean[]{false, true}) {
            for (var rule : rules.food()) {
                if (rule.farmersDelight() && (!mods.farmersDelight || !AcquisitionConfig.FARMERS_DELIGHT.get())) continue;
                for (String value : rule.items()) {
                    var selector = selectors.get(value);
                    if (selector.tag != tags || !selector.matches(Registries.ITEM, stack.getItemHolder())) continue;
                    evaluate(player, data, Route.FOOD,
                            List.of(new Candidate(Condition.GASTROENTERITIS, rule.chance(), null)), 1);
                    return;
                }
            }
        }
    }

    private void evaluate(ServerPlayer player, CompoundTag data, Route route, List<Candidate> candidates, double scale) {
        if (candidates.isEmpty() || !NaturalCases.hasSpace(data)) return;
        double multiplier = scale * AcquisitionConfig.GLOBAL.get();
        if (multiplier == 0) return;
        int season = mods.season(player.serverLevel(), player.serverLevel().getBiome(player.blockPosition()));
        var baseline = new double[CONDITIONS.length];
        var reduced = new double[CONDITIONS.length];
        var protections = new HashMap<Condition, List<Protection>>();
        var curios = route == Route.PROXIMITY || route == Route.ENVIRONMENT
                ? mods.curios(player, stack -> rules.gear().stream().anyMatch(
                    gear -> gear.slot().equals("curios") && matchesItem(gear.items(), stack))) : List.<ItemStack>of();
        for (var candidate : candidates) {
            Condition condition = candidate.condition;
            if (!NaturalCases.eligible(data, condition)) continue;
            int index = condition.ordinal();
            var disease = rules.disease(condition);
            double raw = candidate.chance * multiplier * (season < 0 ? 1 : disease.seasons()[season]);
            if (raw <= 0) continue;
            Route actualRoute = candidate.trigger == Trigger.MINING ? Route.MINING : route;
            var worn = equipment(player, actualRoute, candidate.trigger, disease.respiratory(), curios);
            double risk = raw;
            for (var protection : worn) risk *= 1 - protection.reduction;
            baseline[index] = Math.max(baseline[index], raw);
            if (risk >= reduced[index]) {
                reduced[index] = risk;
                protections.put(condition, worn);
            }
        }
        var outcome = AcquisitionRoll.protectedOutcome(player.getRandom().nextDouble(), baseline, reduced);
        if (outcome.index() < 0) return;
        Condition chosen = CONDITIONS[outcome.index()];
        if (!outcome.prevented()) {
            if (NaturalCases.eligible(data, chosen)) NaturalCases.start(player, data, chosen, rules.disease(chosen));
            return;
        }
        for (var protection : protections.getOrDefault(chosen, List.of())) {
            if (protection.slot != null) protection.stack.hurtAndBreak(1, player, protection.slot);
            else protection.stack.hurtAndBreak(1, player.serverLevel(), player, item -> {});
        }
    }

    private List<Protection> equipment(ServerPlayer player, Route route, Trigger trigger, boolean respiratory,
                                         List<ItemStack> curios) {
        var worn = new ArrayList<Protection>();
        for (var rule : rules.gear()) {
            if (!rule.routes().contains(route) || rule.respiratory() && !respiratory
                    || !rule.triggers().isEmpty() && !rule.triggers().contains(trigger)) continue;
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

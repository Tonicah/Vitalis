package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import com.mojang.brigadier.arguments.BoolArgumentType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class NaturalDiseaseEvents {
    private static AcquisitionRules rules;
    private static Exposure exposure;
    static Clothing clothing;

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(NaturalDiseaseEvents::startServer);
        bus.addListener(NaturalDiseaseEvents::stopServer);
        bus.addListener(NaturalDiseaseEvents::tick);
        bus.addListener(NaturalDiseaseEvents::consume);
        bus.addListener(EventPriority.LOWEST, NaturalDiseaseEvents::mine);
        bus.addListener(NaturalDiseaseEvents::rest);
        bus.addListener(NaturalCases::clonePlayer);
        bus.addListener(EventPriority.LOWEST, NaturalDiseaseEvents::death);
        bus.addListener(EventPriority.LOWEST, NaturalDiseaseEvents::limitAsthmaDamage);
        bus.addListener(NaturalDiseaseEvents::commands);
    }

    private static final class DiseaseDamage extends DamageSource {
        private final ServerPlayer victim;
        private LivingDeathEvent fatal;
        private final Condition condition;

        DiseaseDamage(ServerPlayer player, Condition condition) {
            super(player.damageSources().magic().typeHolder());
            victim = player;
            this.condition = condition;
        }

        @Override
        public Component getLocalizedDeathMessage(net.minecraft.world.entity.LivingEntity entity) {
            return entity == victim ? deathMessage(entity.getDisplayName(), condition) : super.getLocalizedDeathMessage(entity);
        }
    }

    static Component deathMessage(Component name, Condition condition) {
        return Component.translatable("death.attack.vitalis.disease", name, Condition.display(condition.id));
    }

    static void testDamage(ServerPlayer player, Condition condition) {
        player.hurt(new DiseaseDamage(player, condition), 6f);
    }

    private static void death(LivingDeathEvent event) {
        if (event.getSource() instanceof DiseaseDamage source && event.getEntity() == source.victim) {
            source.fatal = event;
        }
    }

    static float damageLimit(Condition condition, float health, float amount) {
        return condition == Condition.ASTHMA ? Math.min(6f, Math.min(amount, Math.max(0f, health - 1f))) : amount;
    }

    private static void limitAsthmaDamage(LivingDamageEvent.Pre event) {
        if (event.getSource() instanceof DiseaseDamage source && event.getEntity() == source.victim
                && source.condition == Condition.ASTHMA) {
            event.setNewDamage(damageLimit(source.condition, source.victim.getHealth(), event.getNewDamage()));
        }
    }

    static boolean fatalPulse(boolean attributed, boolean canceled, boolean dead) {
        return attributed && !canceled && dead;
    }

    static void damage(ServerPlayer player, CompoundTag data, NaturalCases.Symptoms pulse) {
        float amount = damageLimit(pulse.condition(), player.getHealth(), 6f);
        if (amount <= 0f) return;
        var source = new DiseaseDamage(player, pulse.condition());
        player.hurt(source, amount);
        if (fatalPulse(source.fatal != null, source.fatal != null && source.fatal.isCanceled(), player.isDeadOrDying())) {
            NaturalCases.finishFatal(data, pulse, rules);
        }
    }

    private static void startServer(ServerStartedEvent event) {
        rules = loadRules();
        LogUtils.getLogger().info("Vitalis: exposición {} s, espontánea {} s, migración en memoria {}",
                AcquisitionConfig.exposureSeconds(), AcquisitionConfig.spontaneousSeconds(), AcquisitionConfig.MIGRATE.get());
        clothing = rules == null ? null : Clothing.load(rules);
        exposure = rules == null ? null : new Exposure(rules, new OptionalExposureMods(), clothing);
        if (rules == null) {
            try {
                rules = AcquisitionRules.defaults();
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
        }
    }

    private static AcquisitionRules loadRules() {
        var path = FMLPaths.CONFIGDIR.get().resolve(AcquisitionRules.FILE);
        try {
            if (Files.notExists(path)) {
                try (var defaults = AcquisitionRules.class.getResourceAsStream("/" + AcquisitionRules.FILE)) {
                    Files.copy(java.util.Objects.requireNonNull(defaults), path);
                }
            }
            try (var reader = Files.newBufferedReader(path)) {
                return BalanceMigration.read(reader, AcquisitionConfig.MIGRATE.get()).upgradeSuit();
            }
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().error("Vitalis: reglas inválidas en {}. Adquisición natural desactivada.", path, error);
            return null;
        }
    }

    private static void stopServer(ServerStoppedEvent event) {
        DebugMonitor.clear();
        exposure = null;
        clothing = null;
        rules = null;
    }

    private static String blocked(ServerPlayer player, CompoundTag data) {
        if (exposure == null) return label("invalid");
        if (!AcquisitionConfig.ENABLED.get()) return label("disabled");
        if (!player.isAlive()) return label("dead");
        if (player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) return label("mode");
        if (data.getLong("age") < data.getLong("protectedUntil")) return label("protected");
        return null;
    }

    private static boolean begin(ServerPlayer player, CompoundTag data, String source, boolean food, DebugMonitor.Session debug) {
        String reason = NaturalCases.hasSpace(data, food) ? blocked(player, data) : label("occupied");
        if (debug != null) {
            debug.begin(source);
            if (reason != null) debug.skip(reason);
        }
        return reason == null;
    }

    private static void tick(PlayerTickEvent.Post event) {
        if (rules == null || !(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        int offset = player.getUUID().hashCode();
        if (Math.floorMod(player.tickCount + offset, 20) != 0) return;
        var data = NaturalCases.initialize(player);
        DebugMonitor.refresh(player);
        var debug = DebugMonitor.observing(player);
        long age = data.getLong("age");
        boolean presenting = data.getBoolean("presenting");
        List<NaturalCases.Symptoms> symptoms;
        if (data.getCompound("cases").isEmpty()) {
            data.putLong("age", age + 1);
            symptoms = List.of();
        } else {
            symptoms = NaturalCases.advance(player, data, rules);
        }
        if (!ClinicalItem.testing(player)) {
            if (presenting || !symptoms.isEmpty()) ClinicalItem.presentNatural(player, data, symptoms);
            data.putBoolean("presenting", !symptoms.isEmpty());
        }
        if (!player.isAlive()) return;
        boolean scan = Math.floorMod(age + offset, AcquisitionConfig.exposureSeconds()) == 0;
        int broken = scan || debug != null ? MiningWindow.count(data) : 0;
        if (debug != null && broken == 0) debug.block = label("na");
        if (scan) {
            if (begin(player, data, label("nearby"), false, debug)) exposure.proximity(player, data, debug);
            if (begin(player, data, label("environment"), false, debug)) exposure.environment(player, data, broken, debug);
        }
        if (age >= AcquisitionConfig.spontaneousSeconds()
                && Math.floorMod(age + offset, AcquisitionConfig.spontaneousSeconds()) == 0
                && begin(player, data, label("spontaneous"), false, debug)) exposure.spontaneous(player, data, debug);
        if (debug != null) debug.send(player, data, blocked(player, data), offset, exposure, broken);
    }

    private static void consume(LivingEntityUseItemEvent.Finish event) {
        if (rules == null || !(event.getEntity() instanceof ServerPlayer player)
                || !event.getItem().has(DataComponents.FOOD)) return;
        var data = NaturalCases.initialize(player);
        var debug = DebugMonitor.observing(player);
        if (begin(player, data, label("food"), true, debug)) exposure.food(player, data, event.getItem(), debug);
    }

    private static void mine(BlockEvent.BreakEvent event) {
        if (exposure == null || !(event.getPlayer() instanceof ServerPlayer player)
                || !AcquisitionConfig.ENABLED.get() || !AcquisitionConfig.MINING.get()
                || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL
                || AcquisitionConfig.DEPTH.get(AcquisitionRoll.depth(event.getPos().getY())).get() == 0) return;
        var data = NaturalCases.initialize(player);
        if (exposure.miningBlock(event.getState().getBlockHolder())) {
            MiningWindow.record(data);
            var debug = DebugMonitor.observing(player);
            if (debug != null) debug.block = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                    .getKey(event.getState().getBlock()).toString();
        }
    }

    private static void rest(PlayerWakeUpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getSleepTimer() >= 100) {
            var data = NaturalCases.initialize(player);
            data.putLong("restedUntil", data.getLong("age") + AcquisitionConfig.REST_SECONDS.get());
        }
    }

    private static void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(commandTree());
    }

    static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> commandTree() {
        return literal("vitalis").requires(source -> source.hasPermission(2))
                .then(literal("infect").then(argument("player", EntityArgument.player())
                        .then(infectionArguments())))
                .then(literal("recover").then(argument("player", EntityArgument.player())
                        .executes(context -> recover(context.getSource(), EntityArgument.getPlayer(context, "player"), null))
                        .then(conditionArgument().executes(context -> recover(context.getSource(),
                                EntityArgument.getPlayer(context, "player"), StringArgumentType.getString(context, "disease"))))))
                .then(literal("complication").then(argument("player", EntityArgument.player())
                        .then(conditionArgument().executes(context -> complicate(context.getSource(),
                                EntityArgument.getPlayer(context, "player"),
                                Condition.fromId(StringArgumentType.getString(context, "disease")))))))
                .then(literal("cure").then(argument("player", EntityArgument.player()).executes(context -> {
                    var player = EntityArgument.getPlayer(context, "player");
                    ClinicalItem.cancelNatural(player);
                    return feedback(context.getSource(), "cured");
                })))
                .then(literal("status").then(argument("player", EntityArgument.player()).executes(context -> {
                    var data = NaturalCases.read(EntityArgument.getPlayer(context, "player"));
                    return feedback(context.getSource(), "status", names(data.getCompound("cases").getAllKeys()),
                            immunities(data));
                })))
                .then(literal("testimmunity").then(argument("player", EntityArgument.player())
                        .then(argument("enabled", BoolArgumentType.bool()).executes(context -> {
                            var player = EntityArgument.getPlayer(context, "player");
                            boolean enabled = BoolArgumentType.getBool(context, "enabled");
                            var data = NaturalCases.initialize(player);
                            data.putBoolean("testImmunity", enabled);
                            return feedback(context.getSource(), enabled ? "test_immunity_on" : "test_immunity_off");
                        }))))
                .then(literal("immunity").then(argument("player", EntityArgument.player())
                        .then(conditionArgument().then(argument("seconds", IntegerArgumentType.integer(0, 604800))
                                .executes(context -> {
                                    var player = EntityArgument.getPlayer(context, "player");
                                    var condition = Condition.fromId(StringArgumentType.getString(context, "disease"));
                                    if (condition == null) return failure(context.getSource(), "unknown");
                                    long seconds = IntegerArgumentType.getInteger(context, "seconds");
                                    var data = NaturalCases.initialize(player);
                                    data.getCompound("immunity").putLong(condition.id, data.getLong("age") + seconds);
                                    return feedback(context.getSource(), "updated");
                                })))));
    }

    static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> infectionArguments() {
        var phase = argument("phase", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                        Arrays.stream(NaturalCases.StartPhase.values()).map(value -> value.name().toLowerCase(Locale.ROOT)), builder))
                .executes(context -> infect(context, 3));
        var grade = argument("grade", IntegerArgumentType.integer(1, 5))
                .executes(context -> infect(context, 2)).then(phase);
        var seconds = argument("seconds", IntegerArgumentType.integer(1, Integer.MAX_VALUE / 20))
                .executes(context -> infect(context, 1)).then(grade);
        return conditionArgument().executes(context -> infect(context, 0)).then(seconds);
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> conditionArgument() {
        return argument("disease", StringArgumentType.word()).suggests((context, builder) ->
                SharedSuggestionProvider.suggest(Arrays.stream(Condition.values()).map(condition -> condition.id), builder));
    }

    private static Component names(java.util.Set<String> ids) {
        var result = Component.literal("[");
        for (String id : ids) {
            if (!result.getSiblings().isEmpty()) result.append(", ");
            result.append(Condition.display(id));
        }
        return result.append("]");
    }

    private static Component immunities(CompoundTag data) {
        var immunity = data.getCompound("immunity");
        var remaining = new java.util.TreeMap<String, Long>();
        for (String id : immunity.getAllKeys()) {
            long seconds = immunity.getLong(id) - data.getLong("age");
            if (seconds > 0) remaining.put(id, seconds);
        }
        var result = Component.literal("{");
        remaining.forEach((id, seconds) -> {
            if (!result.getSiblings().isEmpty()) result.append(", ");
            result.append(Condition.display(id)).append("=" + seconds);
        });
        return result.append("}");
    }

    private static int recover(CommandSourceStack source, ServerPlayer player, String id) {
        var data = NaturalCases.read(player);
        var cases = data.getCompound("cases");
        if (cases.isEmpty()) return failure(source, "none");
        if (id == null) {
            if (cases.size() != 1) return failure(source, "select", names(cases.getAllKeys()));
            id = cases.getAllKeys().iterator().next();
        }
        var condition = Condition.fromId(id);
        if (condition == null || !cases.contains(id)) return failure(source, "inactive");
        NaturalCases.recover(data, condition, rules.disease(condition));
        return feedback(source, "recovered", Condition.display(id));
    }

    private static int complicate(CommandSourceStack source, ServerPlayer player, Condition target) {
        if (exposure == null) return failure(source, "invalid");
        if (target == null || target.reserved()) return failure(source, "unknown_complication");
        var data = NaturalCases.read(player);
        var cases = data.getCompound("cases");
        long age = data.getLong("age");
        Condition primary = null;
        for (String id : cases.getAllKeys()) {
            var candidate = Condition.fromId(id);
            if (candidate == null || rules.disease(candidate).complications().getOrDefault(target.id, 0.0) <= 0) continue;
            var state = cases.getCompound(id);
            if (state.getInt("severity") == 0 || age < state.getLong("acute") || age >= state.getLong("recover")
                    || state.contains("complication") || state.getBoolean("worsened")) continue;
            if (primary != null) return failure(source, "multiple");
            primary = candidate;
        }
        if (primary == null) return failure(source, "incompatible");
        if (primary != target && NaturalCases.hasCurrentCase(data, target)) return failure(source, "active");
        var state = cases.getCompound(primary.id);
        if (primary == target && state.getInt("severity") >= NaturalCases.maxSeverity(rules.disease(primary))) return failure(source, "maximum");
        NaturalCases.applyComplication(state, primary, target, true);
        var debug = DebugMonitor.observing(player);
        if (debug != null) debug.admin(label("complication") + " " + DebugText.disease(primary.id) + " → " + DebugText.disease(target.id));
        return feedback(source, "complication", Condition.display(primary.id), Condition.display(target.id));
    }

    static NaturalCases.StartPhase parsePhase(String name) {
        return NaturalCases.StartPhase.valueOf(name.toUpperCase(Locale.ROOT));
    }

    private static int infect(CommandContext<CommandSourceStack> context, int optional) throws CommandSyntaxException {
        var source = context.getSource();
        var player = EntityArgument.getPlayer(context, "player");
        var condition = Condition.fromId(StringArgumentType.getString(context, "disease"));
        int seconds = optional >= 1 ? IntegerArgumentType.getInteger(context, "seconds") : 0;
        int grade = optional >= 2 ? IntegerArgumentType.getInteger(context, "grade") : 0;
        var phase = NaturalCases.StartPhase.INCUBATION;
        if (optional == 3) {
            try {
                phase = parsePhase(StringArgumentType.getString(context, "phase"));
            } catch (IllegalArgumentException error) {
                return failure(source, "phase");
            }
        }
        if (exposure == null) return failure(source, "invalid");
        if (condition == null) return failure(source, "unknown");
        var data = NaturalCases.initialize(player);
        if (!NaturalCases.hasSpace(data, false) || NaturalCases.hasCurrentCase(data, condition)) {
            return failure(source, "full");
        }
        var rule = rules.disease(condition);
        if (grade > 0 && rule.severity()[grade - 1] == 0) return failure(source, "grade");
        var state = NaturalCases.start(player.getRandom(), data, condition, rule, false, seconds, grade, phase);
        if (state == null) return failure(source, "duration");
        if (phase == NaturalCases.StartPhase.ACUTE) {
            NaturalCases.enterAcute(() -> player.getRandom().nextDouble(), data, state, condition, null, rules);
        }
        var debug = DebugMonitor.observing(player);
        if (debug != null) debug.admin(label("infect") + " " + DebugText.disease(condition.id));
        return feedback(source, "started");
    }

    private static int failure(CommandSourceStack source, String key, Object... args) {
        source.sendFailure(Component.translatable("commands.vitalis." + key, args));
        return 0;
    }

    private static int feedback(CommandSourceStack source, String key, Object... args) {
        source.sendSuccess(() -> Component.translatable("commands.vitalis." + key, args), false);
        return 1;
    }
}

package es.tonicah.vitalis;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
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

    static void register() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(NaturalDiseaseEvents::startServer);
        bus.addListener(NaturalDiseaseEvents::stopServer);
        bus.addListener(NaturalDiseaseEvents::tick);
        bus.addListener(NaturalDiseaseEvents::consume);
        bus.addListener(EventPriority.LOWEST, NaturalDiseaseEvents::mine);
        bus.addListener(NaturalDiseaseEvents::rest);
        bus.addListener(NaturalCases::clonePlayer);
        bus.addListener(NaturalDiseaseEvents::commands);
    }

    private static void startServer(ServerStartedEvent event) {
        rules = loadRules();
        exposure = rules == null ? null : new Exposure(rules, new OptionalExposureMods());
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
                return AcquisitionRules.parse(reader).upgradeSuit();
            }
        } catch (IOException | RuntimeException error) {
            LogUtils.getLogger().error("Vitalis: reglas inválidas en {}. Adquisición natural desactivada.", path, error);
            return null;
        }
    }

    private static void stopServer(ServerStoppedEvent event) {
        DebugMonitor.clear();
        exposure = null;
        rules = null;
    }

    private static String blocked(ServerPlayer player, CompoundTag data) {
        if (exposure == null) return "reglas inválidas";
        if (!AcquisitionConfig.ENABLED.get()) return "desactivada";
        if (!player.isAlive()) return "muerto";
        if (player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) return "fuera de supervivencia";
        if (data.getLong("age") < data.getLong("protectedUntil")) return "protección general";
        return null;
    }

    private static boolean begin(ServerPlayer player, CompoundTag data, String source, boolean food, DebugMonitor.Session debug) {
        String reason = NaturalCases.hasSpace(data, food) ? blocked(player, data) : "plaza ocupada";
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
        boolean scan = Math.floorMod(age + offset, AcquisitionConfig.EXPOSURE_SECONDS.get()) == 0;
        int broken = scan || debug != null ? MiningWindow.count(data) : 0;
        if (debug != null && broken == 0) debug.block = "N/D";
        if (scan) {
            if (begin(player, data, "Proximidad", false, debug)) exposure.proximity(player, data, debug);
            if (begin(player, data, "Entorno", false, debug)) exposure.environment(player, data, broken, debug);
        }
        if (age >= AcquisitionConfig.SPONTANEOUS_SECONDS.get()
                && Math.floorMod(age + offset, AcquisitionConfig.SPONTANEOUS_SECONDS.get()) == 0
                && begin(player, data, "Espontánea", false, debug)) exposure.spontaneous(player, data, debug);
        if (debug != null) debug.send(player, data, blocked(player, data), offset, exposure, broken);
    }

    private static void consume(LivingEntityUseItemEvent.Finish event) {
        if (rules == null || !(event.getEntity() instanceof ServerPlayer player)
                || !event.getItem().has(DataComponents.FOOD)) return;
        var data = NaturalCases.initialize(player);
        var debug = DebugMonitor.observing(player);
        if (begin(player, data, "Comida", true, debug)) exposure.food(player, data, event.getItem(), debug);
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
        event.getDispatcher().register(literal("vitalis").requires(source -> source.hasPermission(2))
                .then(literal("infectar").then(argument("jugador", EntityArgument.player())
                        .then(conditionArgument().executes(context -> infect(context.getSource(),
                                EntityArgument.getPlayer(context, "jugador"),
                                Condition.fromId(StringArgumentType.getString(context, "enfermedad")))))))
                .then(literal("recuperar").then(argument("jugador", EntityArgument.player())
                        .executes(context -> recover(context.getSource(), EntityArgument.getPlayer(context, "jugador"), null))
                        .then(conditionArgument().executes(context -> recover(context.getSource(),
                                EntityArgument.getPlayer(context, "jugador"), StringArgumentType.getString(context, "enfermedad"))))))
                .then(literal("complicacion").then(argument("jugador", EntityArgument.player())
                        .then(conditionArgument().executes(context -> complicate(context.getSource(),
                                EntityArgument.getPlayer(context, "jugador"),
                                Condition.fromId(StringArgumentType.getString(context, "enfermedad")))))))
                .then(literal("curar").then(argument("jugador", EntityArgument.player()).executes(context -> {
                    var player = EntityArgument.getPlayer(context, "jugador");
                    ClinicalItem.cancelNatural(player);
                    return feedback(context.getSource(), "Casos naturales curados.");
                })))
                .then(literal("consultar").then(argument("jugador", EntityArgument.player()).executes(context -> {
                    var data = NaturalCases.read(EntityArgument.getPlayer(context, "jugador"));
                    return feedback(context.getSource(), "Casos: " + data.getCompound("cases").getAllKeys()
                            + " · Inmunidad (s): " + immunityRemaining(data));
                })))
                .then(literal("inmunidad").then(argument("jugador", EntityArgument.player())
                        .then(conditionArgument().then(argument("segundos", IntegerArgumentType.integer(0, 604800))
                                .executes(context -> {
                                    var player = EntityArgument.getPlayer(context, "jugador");
                                    var condition = Condition.fromId(StringArgumentType.getString(context, "enfermedad"));
                                    if (condition == null) return failure(context.getSource(), "Enfermedad desconocida.");
                                    long seconds = IntegerArgumentType.getInteger(context, "segundos");
                                    var data = NaturalCases.initialize(player);
                                    data.getCompound("immunity").putLong(condition.id, data.getLong("age") + seconds);
                                    return feedback(context.getSource(), "Inmunidad actualizada.");
                                }))))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> conditionArgument() {
        return argument("enfermedad", StringArgumentType.word()).suggests((context, builder) ->
                SharedSuggestionProvider.suggest(Arrays.stream(Condition.values()).map(condition -> condition.id), builder));
    }

    private static java.util.Map<String, Long> immunityRemaining(CompoundTag data) {
        var immunity = data.getCompound("immunity");
        var remaining = new java.util.TreeMap<String, Long>();
        for (String id : immunity.getAllKeys()) {
            long seconds = immunity.getLong(id) - data.getLong("age");
            if (seconds > 0) remaining.put(id, seconds);
        }
        return remaining;
    }

    private static int recover(CommandSourceStack source, ServerPlayer player, String id) {
        var data = NaturalCases.read(player);
        var cases = data.getCompound("cases");
        if (cases.isEmpty()) return failure(source, "Sin casos naturales.");
        if (id == null) {
            if (cases.size() != 1) return failure(source, "Indica el caso principal: " + cases.getAllKeys());
            id = cases.getAllKeys().iterator().next();
        }
        var condition = Condition.fromId(id);
        if (condition == null || !cases.contains(id)) return failure(source, "Ese caso principal no está activo.");
        NaturalCases.recover(data, condition, rules.disease(condition));
        return feedback(source, "Recuperación natural de " + id + ".");
    }

    private static int complicate(CommandSourceStack source, ServerPlayer player, Condition target) {
        if (exposure == null) return failure(source, "Reglas de adquisición inválidas.");
        if (target == null) return failure(source, "Complicación desconocida.");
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
            if (primary != null) return failure(source, "Hay varios casos compatibles. Prueba con uno solo.");
            primary = candidate;
        }
        if (primary == null) return failure(source, "Se requiere un caso compatible, sintomático y en fase aguda sin otra complicación.");
        if (primary != target && NaturalCases.hasCurrentCase(data, target)) return failure(source, "Ya está activa.");
        var state = cases.getCompound(primary.id);
        if (primary == target && state.getInt("severity") >= 4) return failure(source, "Gravedad máxima.");
        NaturalCases.applyComplication(state, primary, target, true);
        var debug = DebugMonitor.observing(player);
        if (debug != null) debug.admin("Complicación " + primary.id + " → " + target.id);
        return feedback(source, "Complicación de prueba: " + primary.id + " → " + target.id);
    }

    private static int infect(CommandSourceStack source, ServerPlayer player, Condition condition) {
        if (exposure == null) return failure(source, "Reglas de adquisición inválidas.");
        if (condition == null) return failure(source, "Enfermedad desconocida.");
        var data = NaturalCases.initialize(player);
        if (!NaturalCases.hasSpace(data, false) || NaturalCases.hasCurrentCase(data, condition)) {
            return failure(source, "Sin plaza disponible para este caso.");
        }
        NaturalCases.start(player, data, condition, rules.disease(condition), false);
        var debug = DebugMonitor.observing(player);
        if (debug != null) debug.admin("Infección " + condition.id);
        return feedback(source, "Caso natural iniciado.");
    }

    private static int failure(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal(message));
        return 0;
    }

    private static int feedback(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}

package es.tonicah.vitalis;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

final class DebugMonitor extends Item {
    private static final Map<ServerPlayer, Session> ACTIVE = new WeakHashMap<>();
    private static final Map<ServerPlayer, Boolean> DISABLED = new WeakHashMap<>();

    DebugMonitor() {
        super(new Properties().stacksTo(1));
    }

    private static boolean allowed(ServerPlayer player) {
        if (!player.hasPermissions(2) || DISABLED.containsKey(player)) return false;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).getItem() instanceof DebugMonitor) return true;
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server && server.hasPermissions(2)) {
            if (DISABLED.remove(server) == null) DISABLED.put(server, true);
            refresh(server);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    static void refresh(ServerPlayer player) {
        if (allowed(player)) ACTIVE.computeIfAbsent(player, key -> new Session());
        else if (ACTIVE.remove(player) != null) DebugPayload.send(player, "");
    }

    static Session observing(ServerPlayer player) {
        var session = ACTIVE.get(player);
        return session != null && allowed(player) ? session : null;
    }

    static void clear() {
        ACTIVE.clear();
        DISABLED.clear();
    }

    static String item(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    static String number(double value) {
        return java.math.BigDecimal.valueOf(value).round(new java.math.MathContext(5)).stripTrailingZeros().toString();
    }

    static String percent(double value) {
        return number(value * 100) + "%";
    }

    static final class Session {
        private final ArrayDeque<String> history = new ArrayDeque<>();
        private final Map<String, String> latest = new LinkedHashMap<>();
        String block = "N/D";
        private long start;
        private String route, context;

        void begin(String source) {
            start = System.nanoTime();
            route = source;
            context = "";
        }

        void context(String detail) {
            context = detail;
        }

        void skip(String reason) {
            finish("§eOmitida", reason, null);
        }

        void result(double base, double chance, double draw, boolean positive, String details, AcquisitionRules rules) {
            String risk = chance >= rules.rarity().getOrDefault("very_common", 1.0) ? "crítico"
                    : chance >= rules.rarity().getOrDefault("common", 1.0) ? "alto"
                    : chance >= rules.rarity().getOrDefault("uncommon", 1.0) ? "moderado" : "bajo";
            finish(positive ? "§cPositiva" : "§aNegativa",
                    "base " + percent(base) + " → " + percent(chance) + " · azar " + number(draw) + " " + details,
                    risk + " " + percent(chance));
        }

        private void finish(String status, String detail, String risk) {
            long micros = (System.nanoTime() - start) / 1000;
            String stamp = LocalTime.now().truncatedTo(ChronoUnit.SECONDS).toString() + " " + route;
            if (!route.startsWith("Complicación")) {
                latest.put(route, stamp + " " + (risk == null ? "N/D " + detail : risk) + " " + context);
            }
            if (history.size() == 10) history.removeLast();
            history.addFirst(status + " " + stamp + " " + micros + " µs " + context + " " + detail);
        }

        private static long next(long age, int offset, int period, int minimum) {
            long first = Math.max(age, minimum);
            return first - age + 1 + Math.floorMod(-first - offset, period);
        }

        void send(ServerPlayer player, CompoundTag data, String reason, int offset, Exposure exposure) {
            if (!allowed(player)) return;
            long age = data.getLong("age");
            var out = new StringBuilder("Natural · ").append(reason == null ? "activa" : reason);
            int period = AcquisitionConfig.SPONTANEOUS_SECONDS.get();
            out.append("\nPendiente · entorno/proximidad ")
                    .append(next(age, offset, AcquisitionConfig.EXPOSURE_SECONDS.get(), 0)).append(" s")
                    .append(" · espontánea ").append(next(age, offset, period, period)).append(" s");
            var cases = data.getCompound("cases");
            out.append("\nCasos naturales · ").append(cases.size());
            for (String id : cases.getAllKeys()) {
                var state = cases.getCompound(id);
                long onset = state.getLong("onset");
                String phase = age < onset ? "incubación " + (onset - age) + " s"
                        : age < state.getLong("acute") ? "inicio"
                        : age < state.getLong("recover") ? "aguda" : "recuperación";
                int severity = state.getInt("severity");
                out.append("\n").append(id).append(severity == 0 ? " asintomática" : " G" + (severity + 1))
                        .append(" · ").append(phase).append(" · fin ").append(state.getLong("end") - age).append(" s");
                if (state.contains("complication")) out.append(" + ").append(state.getString("complication"));
                if (state.getBoolean("worsened")) out.append(" + agravamiento");
            }
            if (ClinicalItem.testing(player)) {
                var state = player.getPersistentData().getCompound("vitalis:case");
                var c = Condition.fromId(state.getString("id"));
                int ticks = state.getInt("ticks"), roll = state.getInt("roll");
                if (c != null && Condition.phase(ticks) != null) {
                    out.append("\nFrasco ").append(c.id).append(" G").append(c.severity(ticks, roll))
                            .append(" ").append(Condition.phase(ticks).label).append(" ").append((ticks + 19) / 20).append(" s");
                    if (ticks <= 1200 && c.complication(roll)) out.append(" + neumonía");
                }
            }
            out.append("\nInmunidad ").append(AcquisitionConfig.IMMUNITY.get() ? "activa" : "inactiva");
            var immune = data.getCompound("immunity");
            for (String id : immune.getAllKeys()) {
                long left = immune.getLong(id) - age;
                if (left > 0) out.append(" ").append(id).append(" ").append(left).append(" s");
            }
            countdown(out, "Protección general", data.getLong("protectedUntil") - age);
            countdown(out, "Protección daño", data.getLong("damageAfter") - age);
            countdown(out, "Descanso ×" + AcquisitionConfig.RESTED_MIGRAINE.get(), data.getLong("restedUntil") - age);
            out.append("\nEquipo · ").append(exposure == null ? "N/D" : exposure.gear(player));
            out.append("\nMinería · ").append(data.getInt("minedBlocks")).append(" / 61 · ").append(block);
            out.append("\nPeligrosidad · última muestra por vía");
            if (latest.isEmpty()) out.append(" · N/D");
            for (String sample : latest.values()) out.append("\n").append(sample);
            out.append("\nHistorial · ").append(history.size()).append("/10");
            for (String entry : history) {
                if (out.length() + entry.length() > 31000) break;
                out.append("\n").append(entry);
            }
            DebugPayload.send(player, out.substring(0, Math.min(32000, out.length())));
        }

        private void countdown(StringBuilder out, String name, long seconds) {
            if (seconds > 0) out.append("\n").append(name).append(" ").append(seconds).append(" s");
        }
    }
}

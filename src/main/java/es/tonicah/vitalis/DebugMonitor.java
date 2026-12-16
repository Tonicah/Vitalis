package es.tonicah.vitalis;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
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
        private String evaluation = "N/D", lastRoll = "N/D", infection = "N/D";
        private String rollDetail = "", infectionDetail = "";
        private final Map<String, String> latest = new LinkedHashMap<>();
        String block = "N/D";
        String miningSample;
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

        void contextFactor(String factor) {
            context += " · factor " + factor;
        }

        void season(String name) {
            context += " · estación " + name;
        }

        private String stamp() {
            return LocalTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        }

        void admin(String action) {
            evaluation = stamp() + " · Prueba administrativa · " + action;
        }

        void skip(String reason) {
            evaluation = "Omitida · " + stamp() + " " + route + " · " + reason
                    + " · " + (System.nanoTime() - start) / 1000 + " µs";
            latest.remove(route);
        }

        void result(double base, double chance, double draw, Condition chosen, boolean prevented,
                    String details, AcquisitionRules rules, CompoundTag acquired) {
            long micros = (System.nanoTime() - start) / 1000;
            String risk = chance >= rules.rarity().getOrDefault("very_common", 1.0) ? "crítico"
                    : chance >= rules.rarity().getOrDefault("common", 1.0) ? "alto"
                    : chance >= rules.rarity().getOrDefault("uncommon", 1.0) ? "moderado" : "bajo";
            String time = stamp() + " " + route;
            String outcome = chosen == null ? "Negativa" : prevented ? "Negativa · equipo evitó " + chosen.id
                    : "Positiva · " + chosen.id;
            evaluation = time + " · " + outcome;
            lastRoll = evaluation + "\nBase " + percent(base) + " → " + percent(chance)
                    + " · azar " + java.math.BigDecimal.valueOf(draw).movePointRight(2).stripTrailingZeros().toPlainString()
                    + "% · " + micros + " µs";
            rollDetail = context + "\n" + details;
            if (acquired != null) {
                long started = acquired.getLong("started");
                int grade = acquired.getInt("severity");
                infection = lastRoll + (grade == 0 ? "\nAsintomática" : "\nG" + (grade + 1))
                        + " · incubación " + (acquired.getLong("onset") - started)
                        + " s · duración " + (acquired.getLong("end") - started) + " s";
                infectionDetail = rollDetail;
            }
            if (!route.startsWith("Complicación")) {
                latest.put(route, time + " · " + risk + " " + percent(chance) + " · " + context);
            }
        }

        private static long next(long age, int offset, int period, int minimum) {
            long first = Math.max(age, minimum);
            return first - age + 1 + Math.floorMod(-first - offset, period);
        }

        private String status(CompoundTag currentData, boolean food, String reason) {
            if (!NaturalCases.hasSpace(currentData, food)) return "pausada · límite";
            if ("desactivada".equals(reason)) return reason;
            if (reason != null) return "pausada · " + reason;
            if (food && !AcquisitionConfig.FOOD.get()) return "desactivada";
            return "activa";
        }

        void send(ServerPlayer player, CompoundTag data, String reason, int offset, Exposure exposure, int broken) {
            if (!allowed(player)) return;
            long age = data.getLong("age");
            String general = status(data, false, reason);
            String food = status(data, true, reason);
            boolean nearby = AcquisitionConfig.RADIUS.get() > 0 && (AcquisitionConfig.MOBS.get() || AcquisitionConfig.PLAYERS.get());
            boolean environment = AcquisitionConfig.ENVIRONMENT.get() || AcquisitionConfig.MINING.get();
            boolean spontaneous = AcquisitionConfig.SPONTANEOUS.get();
            if (!nearby && !environment && !spontaneous) general = "desactivada";
            boolean scanning = general.equals("activa");
            if (!scanning || !nearby) latest.remove("Proximidad");
            if (!scanning || !environment) latest.remove("Entorno");
            if (!scanning || !AcquisitionConfig.MINING.get()) miningSample = null;
            if (!scanning || !spontaneous) latest.remove("Espontánea");
            if (!food.equals("activa")) latest.remove("Comida");
            var out = new StringBuilder("General ").append(NaturalCases.count(data, false)).append("/")
                    .append(NaturalCases.limit(false)).append(" · ").append(general);
            int period = AcquisitionConfig.SPONTANEOUS_SECONDS.get();
            long wait = next(age, offset, AcquisitionConfig.EXPOSURE_SECONDS.get(), 0);
            out.append("\nProximidad · ").append(scanning && nearby ? wait + " s" : "N/D")
                    .append("\nEntorno · ").append(scanning && environment ? wait + " s" : "N/D")
                    .append("\nEspontánea · ").append(scanning && spontaneous ? next(age, offset, period, period) + " s" : "N/D")
                    .append("\nComida ").append(NaturalCases.count(data, true)).append("/")
                    .append(NaturalCases.limit(true)).append(" · ").append(food);
            if (food.equals("activa")) out.append(" al comer");
            out.append("\fEquipo · ").append(exposure == null ? "N/D" : exposure.gear(player));
            if (AcquisitionConfig.MINING.get()) {
                int activity = AcquisitionRoll.activity(broken);
                String intensity = switch (activity) {
                    case 0 -> "permanencia";
                    case 1 -> "ligera";
                    case 2 -> "moderada";
                    default -> "intensa";
                };
                double depth = AcquisitionConfig.DEPTH.get(AcquisitionRoll.depth(player.getBlockY())).get();
                out.append("\nMinería · ").append(intensity).append(" ").append(broken).append("/61")
                        .append("\t").append(broken).append("/61")
                        .append("\nActividad ×").append(AcquisitionConfig.ACTIVITY.get(activity).get())
                        .append(" · profundidad ×").append(depth)
                        .append("\nPróxima caducidad · ").append(broken == 0 ? "N/D" : MiningWindow.nextExpiry(data) + " s");
                if (!scanning) out.append("\nRiesgo minero · ").append(general);
                else if (depth == 0) out.append("\nN/D · profundidad sin riesgo");
                else out.append("\nÚltimo escaneo · ").append(miningSample == null ? "N/D" : miningSample);
                if (broken > 0) out.append("\n").append(block);
            } else out.append("\nMinería desactivada");
            out.append("\nÚltimas muestras por vía (históricas)");
            if (latest.isEmpty()) out.append(" · N/D");
            for (String sample : latest.values()) out.append("\n").append(sample);
            out.append("\f");
            var cases = data.getCompound("cases");
            out.append("Casos naturales · ").append(cases.size());
            for (String id : cases.getAllKeys()) {
                var state = cases.getCompound(id);
                long onset = state.getLong("onset");
                String phase = age < onset ? "incubación " + (onset - age) + " s"
                        : age < state.getLong("acute") ? "inicio"
                        : age < state.getLong("recover") ? "aguda" : "recuperación";
                int severity = state.getInt("severity");
                out.append("\n").append(id).append(state.getBoolean("food") ? " · comida" : " · general")
                        .append(severity == 0 ? " asintomática" : " G" + (severity + 1))
                        .append(" · ").append(phase).append(" · fin ").append(state.getLong("end") - age).append(" s");
                out.append("\t").append(severity).append("/4");
                if (age < onset && state.contains("started")) {
                    long startAge = state.getLong("started");
                    out.append("\nIncubación\t").append(age - startAge).append("/").append(onset - startAge);
                }
                if (state.getBoolean("forcedComplication")) out.append("\nPrueba administrativa");
                if (state.contains("complication")) {
                    out.append(age < state.getLong("recover") ? "\nComplicación" : "\nComplicación finalizada")
                            .append(" + ").append(state.getString("complication"));
                }
                if (state.getBoolean("worsened")) out.append("\nComplicación · agravamiento");
            }
            if (ClinicalItem.testing(player)) {
                var state = player.getPersistentData().getCompound("vitalis:case");
                var c = Condition.fromId(state.getString("id"));
                int ticks = state.getInt("ticks"), roll = state.getInt("roll");
                if (c != null && Condition.phase(ticks) != null) {
                    out.append("\nFrasco ").append(c.id).append(" G").append(c.severity(ticks, roll))
                            .append(" ").append(Condition.phase(ticks).label).append(" ").append((ticks + 19) / 20).append(" s");
                    if (ticks <= 1200 && c.complication(roll)) out.append(" + ").append(Condition.PNEUMONIA.id);
                }
            }
            var immune = data.getCompound("immunity");
            boolean any = false;
            for (String id : immune.getAllKeys()) {
                long left = immune.getLong(id) - age;
                if (left <= 0) continue;
                if (!any) out.append("\nInmunidades").append(AcquisitionConfig.IMMUNITY.get() ? "" : " (desactivadas)");
                any = true;
                out.append("\n").append(id).append(" ").append(left).append(" s");
            }
            if (!any) out.append("\nInmunidades: Ninguna");
            countdown(out, "Protección general", data.getLong("protectedUntil") - age);
            countdown(out, "Bienvenida", data.getLong("welcomeUntil") - age);
            countdown(out, "Recuperación", data.getLong("recoveryUntil") - age);
            countdown(out, "Daño tras reaparecer", data.getLong("damageAfter") - age);
            countdown(out, "Descanso ×" + AcquisitionConfig.RESTED_MIGRAINE.get(), data.getLong("restedUntil") - age);
            out.append("\fEvaluación · ").append(evaluation)
                    .append("\nÚltimo sorteo\n").append(lastRoll)
                    .append("\nÚltimo contagio\n").append(infection);
            if (!rollDetail.isEmpty()) out.append("\nDetalle del sorteo\n").append(rollDetail);
            if (!infectionDetail.isEmpty() && !infectionDetail.equals(rollDetail)) {
                out.append("\nDetalle del contagio\n").append(infectionDetail);
            }
            DebugPayload.send(player, out.substring(0, Math.min(32000, out.length())));
        }

        private void countdown(StringBuilder out, String name, long seconds) {
            if (seconds > 0) out.append("\n").append(name).append(" ").append(seconds).append(" s");
        }
    }
}

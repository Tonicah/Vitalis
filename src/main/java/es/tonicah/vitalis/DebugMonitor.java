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
            context += "\nDesencadenante: " + factor;
        }

        void season(String name) {
            context += "\nEstación: " + name;
        }

        private String stamp() {
            return LocalTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        }

        void admin(String action) {
            evaluation = "Hora: " + stamp() + "\nOrigen: Prueba administrativa\nAcción: " + action;
        }

        void skip(String reason) {
            evaluation = "Hora: " + stamp() + "\nOrigen: " + route + "\nEstado: Omitida\nMotivo: " + reason
                    + "\nProcesamiento: " + (System.nanoTime() - start) / 1000 + " µs";
            latest.remove(route);
        }

        void result(double base, double chance, double draw, Condition chosen, boolean prevented,
                    String details, AcquisitionRules rules, CompoundTag acquired) {
            long micros = (System.nanoTime() - start) / 1000;
            String risk = chance >= rules.rarity().getOrDefault("very_common", 1.0) ? "crítico"
                    : chance >= rules.rarity().getOrDefault("common", 1.0) ? "alto"
                    : chance >= rules.rarity().getOrDefault("uncommon", 1.0) ? "moderado" : "bajo";
            String time = "Hora: " + stamp() + "\nOrigen: " + route;
            String outcome = chosen == null ? "Negativa" : prevented ? "Negativa\nPrevención: equipo" : "Positiva";
            evaluation = time + "\nEstado: " + outcome + "\nProcesamiento: " + micros + " µs";
            lastRoll = evaluation + (chosen == null ? "" : "\nSelección: " + chosen.id)
                    + "\nBase conjunta: " + DebugText.percent(base) + "\nFinal conjunta: " + DebugText.percent(chance)
                    + "\nAzar: " + DebugText.percent(draw);
            rollDetail = context.strip() + "\n" + details;
            if (acquired != null) {
                long started = acquired.getLong("started");
                int grade = acquired.getInt("severity");
                infection = lastRoll + "\nGravedad: " + (grade == 0 ? "asintomática" : "G" + (grade + 1))
                        + "\nIncubación: " + (acquired.getLong("onset") - started)
                        + " s\nDuración: " + (acquired.getLong("end") - started) + " s";
                infectionDetail = rollDetail;
            }
            if (!route.startsWith("Complicación")) {
                latest.put(route, time + "\nRiesgo: " + risk + "\nProbabilidad: " + DebugText.percent(chance) + "\n" + context.strip());
            }
        }

        String records() {
            var out = new StringBuilder("# Última evaluación\n").append(evaluation)
                    .append("\n# Último sorteo\n").append(lastRoll)
                    .append("\n# Último contagio\n").append(infection);
            if (!rollDetail.isEmpty()) out.append("\n# Detalle del sorteo\n").append(rollDetail);
            if (!infectionDetail.isEmpty() && !infectionDetail.equals(rollDetail)) {
                out.append("\n# Detalle del contagio\n").append(infectionDetail);
            }
            return out.toString();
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
            var out = new StringBuilder("# Adquisición general\nPlazas: ").append(NaturalCases.count(data, false)).append("/")
                    .append(NaturalCases.limit(false)).append("\nEstado: ").append(general);
            int period = AcquisitionConfig.spontaneousSeconds();
            long wait = next(age, offset, AcquisitionConfig.exposureSeconds(), 0);
            out.append("\n# Próxima evaluación\nProximidad: ").append(scanning && nearby ? wait + " s" : "N/D")
                    .append("\nEntorno: ").append(scanning && environment ? wait + " s" : "N/D")
                    .append("\nEspontánea: ").append(scanning && spontaneous ? next(age, offset, period, period) + " s" : "N/D")
                    .append("\n# Alimentos\nPlazas: ").append(NaturalCases.count(data, true)).append("/")
                    .append(NaturalCases.limit(true)).append("\nEstado: ").append(food);
            if (food.equals("activa")) out.append(" al comer");
            out.append("\n# Integraciones\n").append(exposure == null
                    ? "Serene Seasons: N/D · reglas inválidas\nFarmer's Delight: N/D · reglas inválidas"
                    : exposure.integrations(player));
            out.append("\f# Equipo\n").append(exposure == null ? "N/D" : exposure.gear(player));
            if (AcquisitionConfig.MINING.get()) {
                int activity = AcquisitionRoll.activity(broken);
                String intensity = switch (activity) {
                    case 0 -> "permanencia";
                    case 1 -> "ligera";
                    case 2 -> "moderada";
                    default -> "intensa";
                };
                double depth = AcquisitionConfig.DEPTH.get(AcquisitionRoll.depth(player.getBlockY())).get();
                out.append("\n# Minería\nIntensidad: ").append(intensity).append("\nBloques: ").append(broken).append("/61")
                        .append("\t").append(broken).append("/61")
                        .append("\nActividad ×").append(DebugText.number(AcquisitionConfig.ACTIVITY.get(activity).get()))
                        .append("\nProfundidad ×").append(DebugText.number(depth))
                        .append("\nPróxima caducidad: ").append(broken == 0 ? "N/D" : MiningWindow.nextExpiry(data) + " s");
                if (!scanning) out.append("\nRiesgo minero · ").append(general);
                else if (depth == 0) out.append("\nN/D · profundidad sin riesgo");
                else out.append("\nÚltimo escaneo (histórico): ").append(miningSample == null ? "N/D" : miningSample);
                if (broken > 0) out.append("\nÚltimo bloque: ").append(block);
            } else out.append("\nMinería desactivada");
            out.append("\n# Muestras históricas por vía");
            if (latest.isEmpty()) out.append(" · N/D");
            for (String sample : latest.values()) out.append("\n").append(sample);
            out.append("\f");
            var cases = data.getCompound("cases");
            out.append("# Casos naturales · ").append(cases.size());
            for (String id : cases.getAllKeys()) {
                var state = cases.getCompound(id);
                long onset = state.getLong("onset");
                String phase = age < onset ? "incubación " + (onset - age) + " s"
                        : age < state.getLong("acute") ? "inicio"
                        : age < state.getLong("recover") ? "aguda" : "recuperación";
                int severity = state.getInt("severity");
                out.append("\n# Caso: ").append(id).append(state.getBoolean("food") ? "\nOrigen: comida" : "\nOrigen: general")
                        .append(severity == 0 ? "\nGrado: asintomática" : "\nGrado: G" + (severity + 1))
                        .append("\nFase: ").append(phase).append("\nFin en: ").append(state.getLong("end") - age).append(" s");
                if (state.contains("started")) {
                    long startAge = state.getLong("started");
                    out.append("\t").append(DebugText.elapsed(startAge, age, state.getLong("end")));
                    if (age <= onset && onset > startAge) {
                        out.append("\nIncubación\t").append(DebugText.elapsed(startAge, age, onset));
                    }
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
                    out.append("\n# Frasco\nCaso: ").append(c.id).append("\nGrado: G").append(c.severity(ticks, roll))
                            .append("\nFase: ").append(Condition.phase(ticks).label).append("\nFin en: ").append((ticks + 19) / 20).append(" s");
                    if (ticks <= 1200 && c.complication(roll)) out.append("\nComplicación: ").append(Condition.PNEUMONIA.id);
                }
            }
            var immune = data.getCompound("immunity");
            boolean any = false;
            for (String id : immune.getAllKeys()) {
                long left = immune.getLong(id) - age;
                if (left <= 0) continue;
                if (!any) out.append("\n# Inmunidades").append(AcquisitionConfig.IMMUNITY.get() ? "" : " (desactivadas)");
                any = true;
                out.append("\n").append(id).append(" ").append(left).append(" s");
            }
            if (!any) out.append("\n# Inmunidades\nNinguna");
            out.append("\n# Protecciones");
            countdown(out, "Protección general", data.getLong("protectedUntil") - age);
            countdown(out, "Bienvenida", data.getLong("welcomeUntil") - age);
            countdown(out, "Recuperación", data.getLong("recoveryUntil") - age);
            countdown(out, "Daño tras reaparecer", data.getLong("damageAfter") - age);
            countdown(out, "Descanso ×" + DebugText.number(AcquisitionConfig.RESTED_MIGRAINE.get()), data.getLong("restedUntil") - age);
            out.append("\f").append(records());
            DebugPayload.send(player, out.substring(0, Math.min(32000, out.length())));
        }

        private void countdown(StringBuilder out, String name, long seconds) {
            if (seconds > 0) out.append("\n").append(name).append(" ").append(seconds).append(" s");
        }
    }
}

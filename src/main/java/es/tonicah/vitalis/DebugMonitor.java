package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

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
        private String evaluation = label("na"), lastRoll = label("na"), infection = label("na");
        private String rollDetail = "", infectionDetail = "";
        private final Map<String, String> latest = new LinkedHashMap<>();
        String block = label("na");
        String lastRisk = label("na");
        String lastWear = label("na");
        String miningSample;
        private long start;
        private String route, context;

        void begin(String source) {
            start = System.nanoTime();
            route = source;
            context = "";
        }

        private String lastFood = "";

        void foodRule(String item, FoodRules.Match match) {
            lastFood = label("item") + ": " + item + "\n" + label("rule") + ": "
                    + (match == null ? label("no_rule") : label(match.origin()) + " · " + match.selector());
            context(lastFood);
        }

        void context(String detail) {
            context = detail;
        }

        void contextFactor(String factor) {
            context += "\n" + label("trigger") + ": " + factor;
        }

        void season(String name) {
            context += "\n" + label("season") + ": " + name;
        }

        private String stamp() {
            return LocalTime.now().truncatedTo(ChronoUnit.SECONDS).toString();
        }

        void admin(String action) {
            evaluation = label("time") + ": " + stamp() + "\n" + label("origin") + ": " + label("admin") + "\n" + label("action") + ": " + action;
        }

        void skip(String reason) {
            evaluation = label("time") + ": " + stamp() + "\n" + label("origin") + ": " + route + "\n" + label("status") + ": " + label("skipped") + "\n" + label("reason") + ": " + reason
                    + "\n" + label("processing") + ": " + (System.nanoTime() - start) / 1000 + " µs";
            latest.remove(route);
        }

        void result(double base, double chance, double draw, Condition chosen, boolean prevented,
                    String details, AcquisitionRules rules, CompoundTag acquired) {
            result(base, chance, draw, chosen, prevented, details, rules, acquired, false);
        }

        void result(double base, double chance, double draw, Condition chosen, boolean prevented,
                    String details, AcquisitionRules rules, CompoundTag acquired, boolean testBlocked) {
            long micros = (System.nanoTime() - start) / 1000;
            String risk = route.equals(label("food")) ? DebugText.foodRisk(chance)
                    : chance >= rules.rarity().getOrDefault("very_common", 1.0) ? label("critical")
                    : chance >= rules.rarity().getOrDefault("common", 1.0) ? label("high")
                    : chance >= rules.rarity().getOrDefault("uncommon", 1.0) ? label("medium") : label("low");
            String time = label("time") + ": " + stamp() + "\n" + label("origin") + ": " + route;
            String outcome = chosen == null ? label("negative") : prevented ? label("negative") + "\n" + label("prevention") + ": " + label("gear_value") : label("positive");
            if (testBlocked) outcome = label("positive") + "\n" + label("prevention") + ": " + label("test_immunity");
            evaluation = time + "\n" + label("status") + ": " + outcome + "\n" + label("processing") + ": " + micros + " µs";
            lastRoll = evaluation + (chosen == null ? "" : "\n" + label("selected") + ": " + DebugText.disease(chosen.id))
                    + "\n" + label("base_total") + ": " + DebugText.percent(base) + "\n" + label("final_total") + ": " + DebugText.percent(chance)
                    + "\n" + label("draw") + ": " + DebugText.percent(draw);
            rollDetail = context.strip() + "\n" + details;
            if (acquired != null) {
                long started = acquired.getLong("started");
                int grade = acquired.getInt("severity");
                infection = lastRoll + "\n" + label("severity") + ": " + (grade == 0 ? label("asymptomatic") : "G" + (grade + 1))
                        + "\n" + label("incubation") + ": " + (acquired.getLong("onset") - started)
                        + " s\n" + label("duration") + ": " + (acquired.getLong("end") - started) + " s";
                infectionDetail = rollDetail;
            }
            if (!route.startsWith(label("complication"))) {
                latest.put(route, time + "\n" + label("risk") + ": " + risk + "\n" + label("chance") + ": " + DebugText.percent(chance) + "\n" + context.strip());
            }
        }

        String records() {
            var out = new StringBuilder("# " + label("evaluation") + "\n").append(evaluation)
                    .append("\n# " + label("roll") + "\n").append(lastRoll)
                    .append("\n# " + label("infection") + "\n").append(infection);
            if (!rollDetail.isEmpty()) out.append("\n# " + label("roll_details") + "\n").append(rollDetail);
            if (!infectionDetail.isEmpty() && !infectionDetail.equals(rollDetail)) {
                out.append("\n# " + label("infection_details") + "\n").append(infectionDetail);
            }
            return out.toString();
        }

        private static long next(long age, int offset, int period, int minimum) {
            long first = Math.max(age, minimum);
            return first - age + 1 + Math.floorMod(-first - offset, period);
        }

        private String status(CompoundTag currentData, boolean food, String reason) {
            if (!NaturalCases.hasSpace(currentData, food)) return label("paused") + " · " + label("limit");
            if (label("disabled").equals(reason)) return reason;
            if (reason != null) return label("paused") + " · " + reason;
            if (food && !AcquisitionConfig.FOOD.get()) return label("disabled");
            return label("enabled");
        }

        void send(ServerPlayer player, CompoundTag data, String reason, int offset, Exposure exposure, int broken) {
            if (!allowed(player)) return;
            long age = data.getLong("age");
            String general = status(data, false, reason);
            String food = status(data, true, reason);
            boolean nearby = AcquisitionConfig.RADIUS.get() > 0 && (AcquisitionConfig.MOBS.get() || AcquisitionConfig.PLAYERS.get());
            boolean environment = AcquisitionConfig.ENVIRONMENT.get() || AcquisitionConfig.MINING.get();
            boolean spontaneous = AcquisitionConfig.SPONTANEOUS.get();
            if (!nearby && !environment && !spontaneous) general = label("disabled");
            boolean scanning = general.equals(label("enabled"));
            if (!scanning || !nearby) latest.remove(label("nearby"));
            if (!scanning || !environment) latest.remove(label("environment"));
            if (!scanning || !AcquisitionConfig.MINING.get()) miningSample = null;
            if (!scanning || !spontaneous) latest.remove(label("spontaneous"));
            if (!food.equals(label("enabled"))) latest.remove(label("food"));
            var out = new StringBuilder("# " + label("acquisition") + "\n" + label("slots") + ": ").append(NaturalCases.count(data, false)).append("/")
                    .append(NaturalCases.limit(false)).append("\n" + label("status") + ": ").append(general)
                    .append("\n" + label("test_immunity") + ": ").append(label(data.getBoolean("testImmunity") ? "active" : "disabled"));
            int period = AcquisitionConfig.spontaneousSeconds();
            long wait = next(age, offset, AcquisitionConfig.exposureSeconds(), 0);
            out.append("\n# " + label("next") + "\n" + label("nearby") + ": ").append(scanning && nearby ? wait + " s" : label("na"))
                    .append("\n" + label("environment") + ": ").append(scanning && environment ? wait + " s" : label("na"))
                    .append("\n" + label("spontaneous") + ": ").append(scanning && spontaneous ? next(age, offset, period, period) + " s" : label("na"))
                    .append("\n# " + label("foods") + "\n" + label("slots") + ": ").append(NaturalCases.count(data, true)).append("/")
                    .append(NaturalCases.limit(true)).append("\n" + label("status") + ": ").append(food);
            if (food.equals(label("enabled"))) {
                out.append(" " + label("on_eat"));
                if (!lastFood.isEmpty()) out.append("\n").append(lastFood);
            }
            out.append("\n# " + label("integrations") + "\n").append(exposure == null
                    ? "Serene Seasons: " + label("na") + " · " + label("invalid") + "\nFarmer's Delight: " + label("na") + " · " + label("invalid")
                    : exposure.integrations(player));
            out.append("\f");
            if (AcquisitionConfig.MINING.get()) {
                int activity = AcquisitionRoll.activity(broken);
                String intensity = switch (activity) {
                    case 0 -> label("idle");
                    case 1 -> label("light");
                    case 2 -> label("moderate");
                    default -> label("intense");
                };
                double depth = AcquisitionConfig.DEPTH.get(AcquisitionRoll.depth(player.getBlockY())).get();
                out.append("\n# " + label("mining") + "\n" + label("intensity") + ": ").append(intensity).append("\n" + label("blocks") + ": ").append(broken).append("/61")
                        .append("\t").append(broken).append("/61")
                        .append("\n" + label("activity") + " ×").append(DebugText.number(AcquisitionConfig.ACTIVITY.get(activity).get()))
                        .append("\n" + label("depth") + " ×").append(DebugText.number(depth))
                        .append("\n" + label("expiry") + ": ").append(broken == 0 ? label("na") : MiningWindow.nextExpiry(data) + " s");
                if (!scanning) out.append("\n" + label("mining_risk") + " · ").append(general);
                else if (depth == 0) out.append("\n" + label("na") + " · " + label("safe_depth"));
                else out.append("\n" + label("scan") + ": ").append(miningSample == null ? label("na") : miningSample);
                if (broken > 0) out.append("\n" + label("block") + ": ").append(block);
            } else out.append("\n" + label("mining_off"));
            out.append("\n# " + label("history"));
            if (latest.isEmpty()) out.append(" · " + label("na"));
            for (String sample : latest.values()) out.append("\n").append(sample);
            out.append("\f");
            var cases = data.getCompound("cases");
            out.append("# " + label("cases") + " · ").append(cases.size());
            for (String id : cases.getAllKeys()) {
                var state = cases.getCompound(id);
                long onset = state.getLong("onset");
                String phase = age < onset ? label("incubating") + " " + (onset - age) + " s"
                        : age < state.getLong("acute") ? label("early")
                        : age < state.getLong("recover") ? label("acute") : label("recovering");
                int severity = state.getInt("severity");
                out.append("\n# " + label("case") + ": ").append(DebugText.disease(id)).append(state.getBoolean("food") ? "\n" + label("origin") + ": " + label("food_origin") : "\n" + label("origin") + ": " + label("default_origin"))
                        .append(severity == 0 ? "\n" + label("grade") + ": " + label("asymptomatic") : "\n" + label("grade") + ": G" + (severity + 1))
                        .append("\n" + label("phase") + ": ").append(phase).append("\n" + label("ends") + ": ").append(state.getLong("end") - age).append(" s");
                if (state.contains("started")) {
                    long startAge = state.getLong("started");
                    out.append("\t").append(DebugText.elapsed(startAge, age, state.getLong("end")));
                    if (age <= onset && onset > startAge) {
                        out.append("\n" + label("incubation") + "\t").append(DebugText.elapsed(startAge, age, onset));
                    }
                }
                if (state.getBoolean("forcedComplication")) out.append("\n" + label("admin"));
                if (state.contains("complication")) {
                    out.append("\n").append(DebugText.complication(state.getString("complication"), age >= state.getLong("recover")));
                }
                if (state.getBoolean("worsened")) out.append("\n" + label("complication") + " · " + label("worse"));
            }
            if (ClinicalItem.testing(player)) {
                var state = player.getPersistentData().getCompound("vitalis:case");
                var c = Condition.fromId(state.getString("id"));
                int ticks = state.getInt("ticks"), roll = state.getInt("roll");
                if (c != null && Condition.phase(ticks) != null) {
                    out.append("\n# " + label("vial") + "\n" + label("case") + ": ").append(DebugText.disease(c.id)).append("\n" + label("grade") + ": G").append(c.severity(ticks, roll))
                            .append("\n" + label("phase") + ": ").append(DebugText.token(Condition.phase(ticks).key())).append("\n" + label("ends") + ": ").append((ticks + 19) / 20).append(" s");
                    if (ticks <= 1200 && c.complication(roll)) out.append("\n" + label("complication") + ": ").append(DebugText.disease(Condition.PNEUMONIA.id));
                }
            }
            var immune = data.getCompound("immunity");
            boolean any = false;
            for (String id : immune.getAllKeys()) {
                long left = immune.getLong(id) - age;
                if (left <= 0) continue;
                if (!any) out.append("\n# " + label("immunities")).append(AcquisitionConfig.IMMUNITY.get() ? "" : " (" + label("off") + ")");
                any = true;
                out.append("\n").append(DebugText.disease(id)).append(" ").append(left).append(" s");
            }
            if (!any) out.append("\n# " + label("immunities") + "\n" + label("none"));
            out.append("\n# " + label("protections"));
            countdown(out, label("protection"), data.getLong("protectedUntil") - age);
            countdown(out, label("welcome"), data.getLong("welcomeUntil") - age);
            countdown(out, label("recovery"), data.getLong("recoveryUntil") - age);
            countdown(out, label("respawn"), data.getLong("damageAfter") - age);
            countdown(out, label("rest") + " ×" + DebugText.number(AcquisitionConfig.RESTED_MIGRAINE.get()), data.getLong("restedUntil") - age);
            out.append("\f").append(records());
            out.append("\f# " + label("gear") + "\n").append(exposure == null ? label("na") : exposure.gear(player))
                    .append("\n# " + label("last_risk") + "\n").append(lastRisk)
                    .append("\n# " + label("last_wear") + "\n").append(lastWear);
            DebugPayload.send(player, DebugText.bounded(out));
        }

        private void countdown(StringBuilder out, String name, long seconds) {
            if (seconds > 0) out.append("\n").append(name).append(" ").append(seconds).append(" s");
        }
    }
}

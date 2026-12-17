package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleSupplier;
import net.minecraft.util.RandomSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class NaturalCases {
    private static final String KEY = "vitalis:natural";
    private static final Condition[] CONDITIONS = Condition.values();

    record Symptoms(Condition condition, CompoundTag state, int phaseTicks, int severity, int seconds, CompoundTag partner) {
        boolean soundTurn() {
            return partner == null || state.getLong("lastNaturalSound") <= partner.getLong("lastNaturalSound");
        }

        double intensity() {
            if (severity == 0) return 0;
            double phase = switch (Condition.phase(phaseTicks)) {
                case EARLY -> .40;
                case PEAK -> 1;
                case RECOVERY -> .20;
            };
            return phase * severity / 4;
        }
    }

    static CompoundTag read(ServerPlayer player) {
        return player.getPersistentData().getCompound(KEY);
    }

    static CompoundTag initialize(ServerPlayer player) {
        var persistent = player.getPersistentData();
        if (persistent.contains(KEY)) {
            var saved = persistent.getCompound(KEY);
            migrateCatalog(saved);
            return saved;
        }
        var data = new CompoundTag();
        data.put("cases", new CompoundTag());
        data.put("immunity", new CompoundTag());
        data.put("history", new CompoundTag());
        data.put("relapses", new CompoundTag());
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) < 100) {
            data.putLong("protectedUntil", AcquisitionConfig.WELCOME_SECONDS.get());
            data.putLong("welcomeUntil", data.getLong("protectedUntil"));
        }
        data.putBoolean("catalog41", true);
        persistent.put(KEY, data);
        return data;
    }

    static void migrateCatalog(CompoundTag data) {
        if (data.getBoolean("catalog41")) return;
        for (String group : java.util.List.of("cases", "immunity", "history", "relapses")) {
            var entries = data.getCompound(group);
            for (String id : java.util.Set.copyOf(entries.getAllKeys())) {
                Condition condition = Condition.fromId(id);
                if (condition == null || (group.equals("cases") || group.equals("relapses")) && !condition.primary()) {
                    entries.remove(id);
                } else if (group.equals("cases")) {
                    var state = entries.getCompound(id);
                    var target = Condition.fromId(state.getString("complication"));
                    if (state.contains("complication") && (target == null || target.reserved())) {
                        state.remove("complication");
                        state.remove("complicationSounds");
                        state.remove("forcedComplication");
                        state.putBoolean("rolledComplication", true);
                    }
                }
            }
        }
        data.putBoolean("catalog41", true);
    }

    static void clonePlayer(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var original = event.getOriginal().getPersistentData();
        if (!original.contains(KEY)) return;
        var data = original.getCompound(KEY).copy();
        if (event.isWasDeath()) protectRespawn(data);
        player.getPersistentData().put(KEY, data);
    }

    static void protectRespawn(CompoundTag data) {
        data.putLong("damageAfter", data.getLong("age") + AcquisitionConfig.RESPAWN_SECONDS.get());
    }

    static Symptoms selectPulse(Symptoms current, Symptoms candidate) {
        if (candidate.severity() != 4 || Condition.phase(candidate.phaseTicks()) != Condition.Phase.PEAK) return current;
        if (current == null || current.condition() == Condition.ASTHMA && candidate.condition() != Condition.ASTHMA) return candidate;
        return current;
    }

    static void finishFatal(CompoundTag data, Symptoms pulse, AcquisitionRules rules) {
        var cases = data.getCompound("cases");
        for (Condition owner : CONDITIONS) {
            if (!cases.contains(owner.id)) continue;
            var state = cases.getCompound(owner.id);
            boolean direct = owner == pulse.condition() && state == pulse.state();
            boolean secondary = state == pulse.partner() && state.get("complicationSounds") == pulse.state()
                    && pulse.condition().id.equals(state.getString("complication"));
            if (!direct && !secondary) continue;
            cases.remove(owner.id);
            var rule = rules.disease(owner);
            if (owner.primary() && rule.chronic()) data.getCompound("relapses").putLong(owner.id, data.getLong("age") + rule.relapseSeconds());
            return;
        }
    }

    static void cancel(CompoundTag data) {
        var cases = data.getCompound("cases");
        for (String id : cases.getAllKeys()) {
            var state = cases.getCompound(id);
            if (state.contains("priorHistory") && !state.getBoolean("priorHistory")) {
                data.getCompound("history").remove(id);
            }
            if (state.contains("priorRelapse")) {
                var relapses = data.getCompound("relapses");
                long prior = state.getLong("priorRelapse");
                if (prior == 0) relapses.remove(id);
                else relapses.putLong(id, prior);
            }
        }
        data.put("cases", new CompoundTag());
        data.remove("presenting");
        data.remove("healingReduction");
    }

    static int limit(boolean food) {
        if (food) return AcquisitionConfig.MAX_FOOD.get();
        return AcquisitionConfig.SIMULTANEOUS.get() ? AcquisitionConfig.MAX_CASES.get() : 1;
    }

    static int count(CompoundTag data, boolean food) {
        var cases = data.getCompound("cases");
        int used = 0;
        for (String id : cases.getAllKeys()) {
            if (cases.getCompound(id).getBoolean("food") == food) used++;
        }
        return used;
    }

    static boolean hasSpace(CompoundTag data, boolean food) {
        return count(data, food) < limit(food);
    }

    static boolean eligible(CompoundTag data, Condition condition, boolean food) {
        long age = data.getLong("age");
        return condition.primary() && age >= data.getLong("protectedUntil") && hasSpace(data, food)
                && !hasCurrentCase(data, condition)
                && (AcquisitionConfig.REINFECTION.get() || !data.getCompound("history").contains(condition.id))
                && (!AcquisitionConfig.IMMUNITY.get() || age >= data.getCompound("immunity").getLong(condition.id));
    }

    static boolean hasCurrentCase(CompoundTag data, Condition condition) {
        var cases = data.getCompound("cases");
        if (cases.contains(condition.id)) return true;
        long age = data.getLong("age");
        for (String id : cases.getAllKeys()) {
            var state = cases.getCompound(id);
            if (condition.id.equals(state.getString("complication")) && age >= state.getLong("acute")
                    && age < state.getLong("recover")) return true;
        }
        return false;
    }

    static void start(ServerPlayer player, CompoundTag data, Condition condition, AcquisitionRules.Disease rule,
                      boolean food) {
        start(player.getRandom(), data, condition, rule, food, 0, 0, StartPhase.INCUBATION);
    }

    enum StartPhase { INCUBATION, INITIAL, ACUTE }

    static CompoundTag start(RandomSource random, CompoundTag data, Condition condition, AcquisitionRules.Disease rule,
                             boolean food, int seconds, int grade, StartPhase phase) {
        var cases = data.getCompound("cases");
        if (!hasSpace(data, food) || hasCurrentCase(data, condition)) return null;
        if (grade < 0 || grade > 5 || grade > 0 && rule.severity()[grade - 1] == 0) return null;
        boolean acute = phase == StartPhase.ACUTE;
        int incubation = 0;
        if (phase == StartPhase.INCUBATION) {
            int min = rule.incubation()[0];
            int max = rule.incubation()[1];
            if (seconds != 0) {
                min = Math.max(1, min);
                max = Math.min(max, seconds - 3);
            }
            if (max < min) return null;
            incubation = min + random.nextInt(max - min + 1);
        }
        int duration = seconds;
        if (seconds == 0) {
            double variation = AcquisitionConfig.VARIATION.get();
            duration = Math.max(incubation + 3, (int) Math.round(rule.duration()
                    * (1 + (2 * random.nextDouble() - 1) * variation)));
        }
        int symptomatic = duration - incubation;
        if (symptomatic < (acute ? 2 : 3)) return null;
        int[] stages = rule.stages();
        int total = (acute ? 0 : stages[0]) + stages[1] + stages[2];
        int early = acute ? 0 : Math.clamp((long) symptomatic * stages[0] / total, 1, symptomatic - 2);
        int recovery = Math.clamp((long) symptomatic * stages[2] / total, 1, symptomatic - early - 1);
        var state = new CompoundTag();
        long age = data.getLong("age");
        state.putBoolean("food", food);
        state.putLong("started", age);
        state.putBoolean("priorHistory", data.getCompound("history").contains(condition.id));
        if (rule.chronic()) state.putLong("priorRelapse", data.getCompound("relapses").getLong(condition.id));
        state.putLong("onset", age + incubation);
        state.putLong("acute", age + incubation + early);
        state.putLong("recover", age + duration - recovery);
        state.putLong("end", age + duration);
        state.putInt("severity", grade == 0 ? severity(rule.severity(), random.nextDouble()) : grade - 1);
        cases.put(condition.id, state);
        if (condition.primary() && rule.chronic()) data.getCompound("relapses").putLong(condition.id, age + duration + rule.relapseSeconds());
        data.getCompound("history").putBoolean(condition.id, true);
        return state;
    }

    static int severity(double[] weights, double draw) {
        double sum = 0;
        for (double weight : weights) sum += weight;
        double point = draw * sum;
        int last = 0;
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] > 0) last = i;
            if (point < weights[i]) return i;
            point -= weights[i];
        }
        return last;
    }

    static void enterAcute(DoubleSupplier random, CompoundTag data, CompoundTag state, Condition condition,
                           DebugMonitor.Session debug, AcquisitionRules rules) {
        if (state.getBoolean("rolledComplication")) return;
        state.putBoolean("rolledComplication", true);
        if (debug != null) debug.begin(label("complication") + " " + DebugText.disease(condition.id));
        rollComplication(random, data, state, condition, rules.disease(condition), debug, rules);
    }

    static List<Symptoms> advance(ServerPlayer player, CompoundTag data, AcquisitionRules rules) {
        long age = data.getLong("age") + 1;
        data.putLong("age", age);
        var cases = data.getCompound("cases");
        var visible = new ArrayList<Symptoms>();
        for (Condition condition : CONDITIONS) {
            if (!cases.contains(condition.id)) continue;
            var state = cases.getCompound(condition.id);
            var rule = rules.disease(condition);
            if (age >= state.getLong("end")) {
                recover(data, condition, rule);
                continue;
            }
            if (age < state.getLong("onset")) continue;
            if (age >= state.getLong("acute") && !state.getBoolean("rolledComplication")) {
                enterAcute(() -> player.getRandom().nextDouble(), data, state, condition, DebugMonitor.observing(player), rules);
            }
            int seconds = (int) (state.getLong("end") - age);
            boolean acute = age >= state.getLong("acute") && age < state.getLong("recover");
            int phaseTicks = age < state.getLong("acute") ? 2000 : acute ? 1000 : 400;
            Condition complication = Condition.fromId(state.getString("complication"));
            boolean paired = acute && complication != null && !cases.contains(complication.id);
            if (paired && !state.contains("complicationSounds")) state.put("complicationSounds", new CompoundTag());
            var secondary = paired ? state.getCompound("complicationSounds") : null;
            int severity = state.getInt("severity");
            if (severity > 0) {
                visible.add(new Symptoms(condition, state, phaseTicks, severity, seconds, secondary));
                if (paired) {
                    visible.add(new Symptoms(complication, secondary, phaseTicks, Math.min(maxSeverity(rules.disease(complication)), Math.max(2, severity)),
                            (int) (state.getLong("recover") - age), state));
                }
            }
        }
        return visible;
    }

    static void recover(CompoundTag data, Condition condition, AcquisitionRules.Disease rule) {
        long age = data.getLong("age");
        data.getCompound("cases").remove(condition.id);
        if (rule.immunity() > 0) data.getCompound("immunity").putLong(condition.id, age + rule.immunity());
        long until = age + AcquisitionConfig.RECOVERY_SECONDS.get();
        data.putLong("recoveryUntil", Math.max(data.getLong("recoveryUntil"), until));
        data.putLong("protectedUntil", Math.max(data.getLong("protectedUntil"), until));
    }

    static void applyComplication(CompoundTag state, Condition primary, Condition target, boolean forced) {
        state.putBoolean("rolledComplication", true);
        if (forced) state.putBoolean("forcedComplication", true);
        if (primary == target) {
            state.putBoolean("worsened", true);
            state.putInt("severity", Math.min(4, state.getInt("severity") + 1));
        } else {
            state.putString("complication", target.id);
        }
    }

    static int maxSeverity(AcquisitionRules.Disease rule) {
        return rule.severity()[4] > 0 ? 4 : 3;
    }

    static void rollComplication(DoubleSupplier random, CompoundTag data, CompoundTag state,
                                         Condition primary, AcquisitionRules.Disease rule,
                                         DebugMonitor.Session debug, AcquisitionRules rules) {
        double multiplier = AcquisitionConfig.COMPLICATION_MULTIPLIER.get();
        if (!AcquisitionConfig.COMPLICATIONS.get() || multiplier == 0 || state.getInt("severity") == 0
                || rule.complications().isEmpty()) {
            if (debug != null) debug.skip(!AcquisitionConfig.COMPLICATIONS.get() || multiplier == 0
                    ? label("disabled") : state.getInt("severity") == 0 ? label("asymptomatic") : label("no_complications"));
            return;
        }
        double factor = switch (state.getInt("severity")) {
            case 1 -> .5;
            case 2 -> 1;
            case 3 -> 2;
            case 4 -> 3;
            default -> 0;
        };
        double[] weights = new double[CONDITIONS.length];
        for (Condition candidate : CONDITIONS) {
            if (candidate.reserved()) continue;
            if (candidate == primary ? state.getInt("severity") < maxSeverity(rule) : !hasCurrentCase(data, candidate)) {
                weights[candidate.ordinal()] = Math.min(1, rule.complications().getOrDefault(candidate.id, 0.0) * factor * multiplier);
            }
        }
        double total = java.util.Arrays.stream(weights).sum();
        if (total == 0) {
            if (debug != null) debug.skip(label("no_compatible"));
            return;
        }
        double draw = random.getAsDouble();
        int selected = AcquisitionRoll.choose(draw, weights);
        if (selected >= 0) applyComplication(state, primary, CONDITIONS[selected], false);
        if (debug != null) {
            var detail = new StringBuilder(label("multiplier") + " ×").append(DebugText.number(multiplier))
                    .append(" · " + label("grade_factor") + " ×").append(DebugText.number(factor));
            for (var entry : rule.complications().entrySet()) {
                var target = Condition.fromId(entry.getKey());
                detail.append("\n# " + label("candidate") + ": ").append(DebugText.disease(target.id)).append("\n" + label("base") + ": ").append(DebugText.percent(entry.getValue()))
                        .append("\n" + label("final") + ": ").append(DebugText.percent(weights[target.ordinal()] / Math.max(1, total)));
            }
            debug.result(Math.min(1, rule.complications().values().stream().mapToDouble(Double::doubleValue).sum()),
                    Math.min(1, total), draw, selected < 0 ? null : CONDITIONS[selected], false, detail.toString(), rules, null);
        }
    }

    static boolean contagious(CompoundTag data, Condition condition, AcquisitionRules.Disease rule) {
        if (rule.player() <= 0) return false;
        var cases = data.getCompound("cases");
        if (!cases.contains(condition.id)) return false;
        long age = data.getLong("age");
        var state = cases.getCompound(condition.id);
        return age < state.getLong("recover") && (age >= state.getLong("onset") || rule.presymptomatic());
    }

    static void chart(ServerPlayer player) {
        var data = read(player);
        long age = data.getLong("age");
        var cases = data.getCompound("cases");
        int severity = 0;
        int visible = 0;
        for (String id : cases.getAllKeys()) {
            var state = cases.getCompound(id);
            if (age >= state.getLong("onset") && state.getInt("severity") > 0) {
                visible++;
                severity = Math.max(severity, state.getInt("severity"));
            }
        }
        player.displayClientMessage(visible == 0 ? Component.translatable("clinical.vitalis.clear")
                : Component.translatable("clinical.vitalis.summary", visible, severity), true);
    }
}

package es.tonicah.vitalis;

import java.util.ArrayList;
import java.util.List;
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
        if (persistent.contains(KEY)) return persistent.getCompound(KEY);
        var data = new CompoundTag();
        data.put("cases", new CompoundTag());
        data.put("immunity", new CompoundTag());
        data.put("history", new CompoundTag());
        data.put("relapses", new CompoundTag());
        if (player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) < 100) {
            data.putLong("protectedUntil", AcquisitionConfig.WELCOME_SECONDS.get());
            data.putLong("welcomeUntil", data.getLong("protectedUntil"));
        }
        persistent.put(KEY, data);
        return data;
    }

    static void clonePlayer(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var original = event.getOriginal().getPersistentData();
        if (!original.contains(KEY)) return;
        var data = original.getCompound(KEY).copy();
        if (event.isWasDeath()) {
            data.putLong("damageAfter", data.getLong("age") + AcquisitionConfig.RESPAWN_SECONDS.get());
        }
        player.getPersistentData().put(KEY, data);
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
        return age >= data.getLong("protectedUntil") && hasSpace(data, food)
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
        var cases = data.getCompound("cases");
        if (!hasSpace(data, food) || hasCurrentCase(data, condition)) return;
        var state = new CompoundTag();
        var random = player.getRandom();
        int incubation = rule.incubation()[0] + random.nextInt(rule.incubation()[1] - rule.incubation()[0] + 1);
        double variation = AcquisitionConfig.VARIATION.get();
        int duration = Math.max(incubation + 3, (int) Math.round(rule.duration()
                * (1 + (2 * random.nextDouble() - 1) * variation)));
        int symptomatic = duration - incubation;
        int[] stages = rule.stages();
        int total = stages[0] + stages[1] + stages[2];
        int early = Math.max(1, Math.min(symptomatic - 2, (int) ((long) symptomatic * stages[0] / total)));
        int recovery = Math.max(1, Math.min(symptomatic - early - 1, (int) ((long) symptomatic * stages[2] / total)));
        long age = data.getLong("age");
        state.putBoolean("food", food);
        state.putLong("started", age);
        state.putBoolean("priorHistory", data.getCompound("history").contains(condition.id));
        if (rule.chronic()) state.putLong("priorRelapse", data.getCompound("relapses").getLong(condition.id));
        state.putLong("onset", age + incubation);
        state.putLong("acute", age + incubation + early);
        state.putLong("recover", age + duration - recovery);
        state.putLong("end", age + duration);
        double sum = 0;
        for (double weight : rule.severity()) sum += weight;
        double point = random.nextDouble() * sum;
        int severity = rule.severity().length - 1;
        for (int i = 0; i < rule.severity().length; i++) {
            if (point < rule.severity()[i]) {
                severity = i;
                break;
            }
            point -= rule.severity()[i];
        }
        state.putInt("severity", severity);
        cases.put(condition.id, state);
        if (rule.chronic()) data.getCompound("relapses").putLong(condition.id, age + duration + rule.relapseSeconds());
        data.getCompound("history").putBoolean(condition.id, true);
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
                state.putBoolean("rolledComplication", true);
                var debug = DebugMonitor.observing(player);
                if (debug != null) debug.begin("Complicación " + condition.id);
                rollComplication(() -> player.getRandom().nextDouble(), data, state, condition, rule, debug, rules);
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
                    visible.add(new Symptoms(complication, secondary, phaseTicks, Math.max(2, severity),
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

    static void rollComplication(java.util.function.DoubleSupplier random, CompoundTag data, CompoundTag state,
                                         Condition primary, AcquisitionRules.Disease rule,
                                         DebugMonitor.Session debug, AcquisitionRules rules) {
        double multiplier = AcquisitionConfig.COMPLICATION_MULTIPLIER.get();
        if (!AcquisitionConfig.COMPLICATIONS.get() || multiplier == 0 || state.getInt("severity") == 0
                || rule.complications().isEmpty()) {
            if (debug != null) debug.skip(!AcquisitionConfig.COMPLICATIONS.get() || multiplier == 0
                    ? "desactivada" : state.getInt("severity") == 0 ? "asintomática" : "sin complicaciones posibles");
            return;
        }
        double[] weights = new double[CONDITIONS.length];
        for (Condition candidate : CONDITIONS) {
            if (candidate == primary || !hasCurrentCase(data, candidate)) {
                weights[candidate.ordinal()] = Math.min(1, rule.complications().getOrDefault(candidate.id, 0.0) * multiplier);
            }
        }
        double total = java.util.Arrays.stream(weights).sum();
        if (total == 0) {
            if (debug != null) debug.skip("sin candidatos compatibles");
            return;
        }
        double draw = random.getAsDouble();
        int selected = AcquisitionRoll.choose(draw, weights);
        if (selected >= 0) applyComplication(state, primary, CONDITIONS[selected], false);
        if (debug != null) {
            var detail = new StringBuilder("Multiplicador ×").append(DebugText.number(multiplier));
            for (var entry : rule.complications().entrySet()) {
                var target = Condition.fromId(entry.getKey());
                detail.append("\n# Candidato: ").append(target.id).append("\nBase: ").append(DebugText.percent(entry.getValue()))
                        .append("\nFinal: ").append(DebugText.percent(weights[target.ordinal()] / Math.max(1, total)));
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
        player.displayClientMessage(Component.literal(visible == 0 ? "Vitalis · Sin síntomas activos"
                : "Vitalis · Casos con síntomas: " + visible + " · Nivel máximo: " + severity), true);
    }
}

package es.tonicah.vitalis;

import java.util.EnumMap;
import java.util.Locale;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

final class CaseSounds {
    private static final EnumMap<Symptom, Supplier<SoundEvent>> EVENTS = new EnumMap<>(Symptom.class);

    static void register(IEventBus bus) {
        DeferredRegister<SoundEvent> registry = DeferredRegister.create(Registries.SOUND_EVENT, "vitalis");
        for (Symptom symptom : Symptom.values()) {
            String name = symptom.name().toLowerCase(Locale.ROOT);
            EVENTS.put(symptom, registry.register(name, id -> SoundEvent.createFixedRangeEvent(id, 12f)));
        }
        registry.register(bus);
    }

    static void natural(ServerPlayer player, CompoundTag data, java.util.List<NaturalCases.Symptoms> cases,
                        NaturalCases.Symptoms dominant, float volume, boolean gestures) {
        if ((!gestures && volume <= 0) || player.isSpectator()) return;
        var emission = schedule(data, cases, dominant, volume > 0, player.getRandom()::nextInt);
        if (emission == null) return;
        var symptoms = emission.source();
        var condition = symptoms.condition();
        var cue = emission.cue();
        var gesture = Gesture.forCue(condition, cue);
        if (gestures && symptoms == dominant && gesture != Gesture.NONE) GesturePayload.send(player, gesture);
        if (volume <= 0) return;
        var sound = EVENTS.get(cue).get();
        float gain = volume * (Condition.phase(symptoms.phaseTicks()) == Condition.Phase.PEAK ? .64f : .45f);
        float pitch = .95f + .1f * player.getRandom().nextFloat();
        if (cue.privateSound()) {
            player.playNotifySound(sound, SoundSource.PLAYERS, gain * .65f, pitch);
        } else {
            player.serverLevel().playSound(null, player.getX(), player.getEyeY(), player.getZ(), sound,
                    SoundSource.PLAYERS, gain, pitch);
        }
    }

    record Emission(NaturalCases.Symptoms source, Symptom cue) {}

    static Emission schedule(CompoundTag data, java.util.List<NaturalCases.Symptoms> cases,
                             NaturalCases.Symptoms dominant, boolean audible, java.util.function.IntUnaryOperator random) {
        if (cases.isEmpty()) return null;
        long age = data.getLong("age");
        boolean dueNow = false;
        for (var candidate : cases) {
            var timer = candidate.state();
            if (!timer.contains("nextNaturalSound")) timer.putLong("nextNaturalSound", age + 3);
            if (timer.getLong("nextNaturalSound") <= age && (audible || candidate == dominant)) dueNow = true;
        }
        if (!dueNow || age < data.getLong("soundAfter")) return null;
        var clock = data.getCompound("cueClock");
        var owners = new EnumMap<Symptom, NaturalCases.Symptoms>(Symptom.class);
        for (var candidate : cases) {
            if (!audible && candidate != dominant) continue;
            var condition = candidate.condition();
            for (var cue : Symptom.active(condition, candidate.phaseTicks(), condition == Condition.COVID ? 65 : 0)) {
                owners.putIfAbsent(cue, candidate);
            }
        }
        NaturalCases.Symptoms selected = null;
        long oldest = Long.MAX_VALUE;
        for (var candidate : cases) {
            long due = candidate.state().getLong("nextNaturalSound");
            if (due > age || due >= oldest) continue;
            boolean ready = false;
            boolean partnerActive = false;
            for (var entry : owners.entrySet()) {
                var timer = entry.getValue().state();
                if (timer == candidate.partner()) partnerActive = true;
                if (timer == candidate.state() && age >= clock.getLong(entry.getKey().name())) ready = true;
            }
            if (!ready || partnerActive && !candidate.soundTurn()) continue;
            selected = candidate;
            oldest = due;
        }
        if (selected == null) return null;
        var choices = new java.util.ArrayList<Symptom>(3);
        long leastRecent = Long.MAX_VALUE;
        for (var entry : owners.entrySet()) {
            if (entry.getValue() != selected) continue;
            var cue = entry.getKey();
            long until = clock.getLong(cue.name());
            if (until > age || until > leastRecent) continue;
            if (until < leastRecent) choices.clear();
            leastRecent = until;
            choices.add(cue);
        }
        var cue = choices.get(random.applyAsInt(choices.size()));
        int pause = Symptom.pauseSeconds(random.applyAsInt(Symptom.MAX_PAUSE - Symptom.MIN_PAUSE + 1));
        selected.state().putLong("nextNaturalSound", age + pause);
        if (audible) {
            clock.putLong(cue.name(), age + pause);
            if (!data.contains("cueClock")) data.put("cueClock", clock);
            selected.state().putLong("lastNaturalSound", age);
            data.putLong("soundAfter", age + 3);
        }
        return new Emission(selected, cue);
    }

    static void tick(ServerPlayer p, CompoundTag state, Condition c, int remaining, int roll, float volume, boolean gestures) {
        if (state.contains("gestureUntil") && remaining <= state.getInt("gestureUntil")) state.remove("gestureUntil");
        if ((!gestures && volume <= 0) || remaining > Condition.DURATION - 60 || p.isSpectator()) return;
        var choices = Symptom.active(c, remaining, roll);
        if (choices.isEmpty()) return;
        boolean complication = remaining <= 1200 && c.complication(roll);
        if (state.contains("nextSound") && remaining > state.getInt("nextSound")) return;

        int next = c == Condition.GASTROENTERITIS && !state.contains("lastSound") ? p.getRandom().nextInt(choices.size()) : 0;
        if (choices.size() > 1 && state.contains("lastSound") && state.getBoolean("lungSounds") == complication) {
            int previous = state.getInt("lastSound");
            next = (previous + 1 + p.getRandom().nextInt(choices.size() - 1)) % choices.size();
        }
        var cue = choices.get(next);
        var phase = Condition.phase(remaining);
        int pause = Symptom.pauseSeconds(p.getRandom().nextInt(Symptom.MAX_PAUSE - Symptom.MIN_PAUSE + 1));
        state.putInt("nextSound", remaining - pause * 20);
        state.putInt("lastSound", next);
        state.putBoolean("lungSounds", complication);

        var gesture = Gesture.forCue(c, cue);
        if (gestures && gesture != Gesture.NONE) {
            GesturePayload.send(p, gesture);
            state.putInt("gestureUntil", remaining - gesture.ticks);
        }
        if (volume <= 0) return;

        float gain = volume * (phase == Condition.Phase.PEAK ? .64f : .45f);
        float pitch = .95f + .1f * p.getRandom().nextFloat();
        var sound = EVENTS.get(cue).get();
        if (cue.privateSound()) {
            p.playNotifySound(sound, SoundSource.PLAYERS, gain * .65f, pitch);
        } else {
            p.serverLevel().playSound(null, p.getX(), p.getEyeY(), p.getZ(), sound,
                    SoundSource.PLAYERS, gain, pitch);
        }
    }
}

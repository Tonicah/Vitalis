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

    private static Supplier<SoundEvent> eyeRub;

    private static SoundEvent sound(Condition condition, Symptom cue) {
        return condition == Condition.CONJUNCTIVITIS && cue == Symptom.RUB ? eyeRub.get() : EVENTS.get(cue).get();
    }

    static void register(IEventBus bus) {
        DeferredRegister<SoundEvent> registry = DeferredRegister.create(Registries.SOUND_EVENT, "vitalis");
        for (Symptom symptom : Symptom.values()) {
            String name = symptom.name().toLowerCase(Locale.ROOT);
            EVENTS.put(symptom, registry.register(name, id -> SoundEvent.createFixedRangeEvent(id, 12f)));
        }
        eyeRub = registry.register("eye_rub", id -> SoundEvent.createFixedRangeEvent(id, 12f));
        registry.register(bus);
    }

    static void natural(ServerPlayer player, CompoundTag data, java.util.List<NaturalCases.Symptoms> cases,
                        NaturalCases.Symptoms dominant, float volume, boolean gestures) {
        if ((!gestures && volume <= 0) || player.isSpectator()) return;
        long age = data.getLong("age");
        NaturalCases.Symptoms symptoms = null;
        long oldest = Long.MAX_VALUE;
        for (var candidate : cases) {
            var timer = candidate.state();
            if (!timer.contains("nextNaturalSound")) timer.putLong("nextNaturalSound", age + 3);
            long due = timer.getLong("nextNaturalSound");
            if (due <= age && due < oldest && (volume > 0 || candidate == dominant)) {
                oldest = due;
                symptoms = candidate;
            }
        }
        if (symptoms == null || age < data.getLong("soundAfter")) return;
        var state = symptoms.state();
        var condition = symptoms.condition();
        var choices = Symptom.active(condition, symptoms.phaseTicks(), condition == Condition.COVID ? 65 : 0);
        if (choices.isEmpty()) return;
        int next = player.getRandom().nextInt(choices.size());
        var cue = choices.get(next);
        int pause = Symptom.pauseSeconds(player.getRandom().nextInt(Symptom.MAX_PAUSE - Symptom.MIN_PAUSE + 1));
        state.putLong("nextNaturalSound", age + pause);
        var gesture = Gesture.forCue(condition, cue);
        if (gestures && symptoms == dominant && gesture != Gesture.NONE) GesturePayload.send(player, gesture);
        if (volume <= 0) return;
        data.putLong("soundAfter", age + 3);
        var sound = sound(condition, cue);
        float gain = volume * (Condition.phase(symptoms.phaseTicks()) == Condition.Phase.PEAK ? .64f : .45f);
        float pitch = .95f + .1f * player.getRandom().nextFloat();
        if (cue.privateSound()) {
            player.playNotifySound(sound, SoundSource.PLAYERS, gain * .65f, pitch);
        } else {
            player.serverLevel().playSound(null, player.getX(), player.getEyeY(), player.getZ(), sound,
                    SoundSource.PLAYERS, gain, pitch);
        }
    }

    static void tick(ServerPlayer p, CompoundTag state, Condition c, int remaining, int roll, float volume, boolean gestures) {
        if (state.contains("gestureUntil") && remaining <= state.getInt("gestureUntil")) state.remove("gestureUntil");
        if ((!gestures && volume <= 0) || remaining > Condition.DURATION - 60 || p.isSpectator()) return;
        var choices = Symptom.active(c, remaining, roll);
        if (choices.isEmpty()) return;
        boolean complication = remaining <= 1200 && c.complication(roll);
        if (state.contains("nextSound") && remaining > state.getInt("nextSound")) return;

        int next = c == Condition.GASTROENTERITIS && !state.contains("lastSound") ? p.getRandom().nextInt(choices.size()) : 0;
        if (state.contains("lastSound") && state.getBoolean("lungSounds") == complication) {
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
        var sound = sound(c, cue);
        if (cue.privateSound()) {
            p.playNotifySound(sound, SoundSource.PLAYERS, gain * .65f, pitch);
        } else {
            p.serverLevel().playSound(null, p.getX(), p.getEyeY(), p.getZ(), sound,
                    SoundSource.PLAYERS, gain, pitch);
        }
    }
}

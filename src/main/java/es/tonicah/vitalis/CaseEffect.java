package es.tonicah.vitalis;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

// The server's case timer owns progression. The icon mirrors it without
// applying an additional attribute penalty or replacing vanilla effects.
final class CaseEffect extends MobEffect {
    private static final EnumMap<Condition, Holder<MobEffect>> TYPES = new EnumMap<>(Condition.class);

    private CaseEffect(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    static void register(IEventBus bus) {
        DeferredRegister<MobEffect> effects = DeferredRegister.create(Registries.MOB_EFFECT, "vitalis");
        for (Condition c : Condition.values()) {
            int color = c.color;
            TYPES.put(c, effects.register(c.id, () -> new CaseEffect(color)));
        }
        effects.register(bus);
    }

    static void clear(ServerPlayer player) {
        for (var type : TYPES.values()) player.removeEffect(type);
    }

    static void syncNatural(ServerPlayer player, Map<Condition, Integer> active) {
        for (var entry : TYPES.entrySet()) {
            Integer remaining = active.get(entry.getKey());
            if (remaining == null) {
                if (player.hasEffect(entry.getValue())) player.removeEffect(entry.getValue());
            } else {
                sync(player, entry.getKey(), remaining);
            }
        }
    }

    static void sync(ServerPlayer player, Condition c, int ticks) {
        Holder<MobEffect> type = TYPES.get(c);
        var active = player.getEffect(type);
        if (active != null && Math.abs(active.getDuration() - ticks) <= 2 && active.showIcon()) return;
        if (active != null) player.removeEffect(type);
        player.addEffect(new MobEffectInstance(type, ticks, 0, false, false, true));
    }
}

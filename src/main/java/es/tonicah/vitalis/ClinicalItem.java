package es.tonicah.vitalis;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class ClinicalItem extends Item {
    private static final String KEY = "vitalis:case";
    private static final ResourceLocation MODIFIER = ResourceLocation.fromNamespaceAndPath("vitalis", "symptom");
    private final Condition scenario;

    ClinicalItem(Condition scenario) {
        super(new Item.Properties().stacksTo(1));
        this.scenario = scenario;
    }

    private static Holder<Attribute> attribute(Condition c) {
        return switch (c) {
            case SWAMP -> Attributes.MOVEMENT_SPEED;
            case SCULK -> Attributes.BLOCK_BREAK_SPEED;
            case END -> Attributes.ATTACK_SPEED;
        };
    }

    // Only remove Vitalis modifiers. Potions and equipment keep their own bonuses.
    private static void clear(ServerPlayer p) {
        p.getPersistentData().remove(KEY);
        for (Condition c : Condition.values()) {
            var a = p.getAttribute(attribute(c));
            if (a != null) a.removeModifier(MODIFIER);
        }
    }

    private static void update(ServerPlayer p, Condition c, Condition.Phase phase) {
        var a = p.getAttribute(attribute(c));
        if (a == null) return;
        var old = a.getModifier(MODIFIER);
        double amount = -phase.penalty / 100.0;
        if (old != null && old.amount() == amount) return;
        a.removeModifier(MODIFIER);
        a.addTransientModifier(new AttributeModifier(MODIFIER, amount,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void report(ServerPlayer p, Condition c, int ticks) {
        var phase = Condition.phase(ticks);
        if (c == null || phase == null) {
            p.displayClientMessage(Component.literal("Vitalis · Sin enfermedad activa").withStyle(ChatFormatting.AQUA), true);
            return;
        }
        int seconds = (ticks + 19) / 20;
        String timer = seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
        p.sendSystemMessage(Component.literal("✚ " + c.title + " · " + phase.label)
                .withStyle(ChatFormatting.AQUA)
                .append(Component.literal("\n" + c.symptom + " −" + phase.penalty + "%  ·  Tiempo restante " + timer)
                        .withStyle(ChatFormatting.WHITE)));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            var state = p.getPersistentData().getCompound(KEY);
            if (scenario == null) {
                if (p.isCreative() && p.isShiftKeyDown()) {
                    clear(p);
                    report(p, null, 0);
                } else report(p, Condition.fromId(state.getString("id")), state.getInt("ticks"));
            } else if (p.isCreative()) {
                clear(p);
                state = new CompoundTag();
                state.putString("id", scenario.id);
                state.putInt("ticks", Condition.DURATION);
                p.getPersistentData().put(KEY, state);
                update(p, scenario, Condition.Phase.EARLY);
                report(p, scenario, Condition.DURATION);
            } else p.displayClientMessage(Component.literal("Caso de prueba exclusivo de creativo"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.getPersistentData().contains(KEY)) return;
        var state = p.getPersistentData().getCompound(KEY);
        int remaining = state.getInt("ticks") - 1;
        var phase = Condition.phase(remaining);
        if (phase == null || !p.isAlive()) {
            clear(p);
            if (p.isAlive()) report(p, null, 0);
            return;
        }
        state.putInt("ticks", remaining);
        boolean changed = phase != Condition.phase(remaining + 1);
        if (!changed && p.tickCount % 20 != 0 && p.tickCount != 1) return;
        var c = Condition.fromId(state.getString("id"));
        if (c == null) { clear(p); return; }
        update(p, c, phase);
        if (changed) report(p, c, remaining);
    }
}

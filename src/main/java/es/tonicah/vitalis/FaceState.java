package es.tonicah.vitalis;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

// Vanilla tracks syncable attributes for both the owner and nearby observers.
// A transient modifier avoids baking the last face into saved player data.
final class FaceState {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("vitalis", "face");
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, "vitalis");
    static final Holder<Attribute> FRAME = ATTRIBUTES.register("face", () ->
            new RangedAttribute("attribute.vitalis.face", 0, 0, FacePattern.ROWS * FacePattern.COLUMNS)
                    .setSyncable(true));

    static void register(IEventBus bus) {
        ATTRIBUTES.register(bus);
        bus.addListener(FaceState::attach);
    }

    private static void attach(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, FRAME);
    }

    static void set(ServerPlayer player, int frame) {
        var attr = player.getAttribute(FRAME);
        if (attr == null) return;
        var current = attr.getModifier(ID);
        if (current != null && current.amount() == frame) return;
        if (current != null) attr.removeModifier(ID);
        if (frame != 0) attr.addTransientModifier(new AttributeModifier(ID, frame, AttributeModifier.Operation.ADD_VALUE));
    }
}

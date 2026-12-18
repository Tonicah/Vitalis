package es.tonicah.vitalis;

import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT)
final class ClothingTooltip {
    @SubscribeEvent
    static void describe(ItemTooltipEvent event) {
        var clothing = ClothingPayload.received;
        var stack = event.getItemStack();
        if (clothing == null || stack.isEmpty()) return;
        String id = DebugMonitor.item(stack);
        var garment = Garment.find(id);
        var profile = clothing.resolve(id, tag -> Outfit.tagged(stack, tag));
        var lines = event.getToolTip();
        boolean wear = false;
        if (profile != null) {
            profile.protection().forEach((key, value) -> lines.add(Component.translatable("tooltip.vitalis.factor",
                    Component.translatable("debug.vitalis.factor_" + key), DebugText.percent(value / 100))));
            wear = profile.wearOnPrevention();
        } else {
            boolean found = false;
            for (var rule : clothing.legacy()) {
                if (rule.items().stream().noneMatch(value -> value.startsWith("#")
                        ? Outfit.tagged(stack, value.substring(1)) : value.equals(id))) continue;
                found = true;
                lines.add(Component.translatable("tooltip.vitalis.factor", rule.slot() + " "
                        + (rule.triggers().isEmpty() ? rule.routes() : rule.triggers()), DebugText.percent(rule.reduction())));
            }
            if (!found && garment == null) return;
            wear = garment != null;
        }
        if (garment != null) {
            lines.add(Component.translatable("tooltip.vitalis.slot", Component.translatable("debug.vitalis.slot_" + garment.slot)));
            if (garment.vanilla == null && !ModList.get().isLoaded("curios")) {
                lines.add(Component.translatable("tooltip.vitalis.requires_curios"));
            }
        }
        if (stack.isDamageableItem()) {
            lines.add(Component.translatable("tooltip.vitalis.durability", stack.getMaxDamage() - stack.getDamageValue(),
                    stack.getMaxDamage()));
            if (!wear) lines.add(Component.translatable("tooltip.vitalis.no_wear"));
        }
    }
}

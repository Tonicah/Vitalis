package es.tonicah.vitalis;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.IItemHandler;

record Outfit(ItemStack stack, EquipmentSlot armor, String curio, boolean visible, Garment garment) {
    private static final EnumSet<EquipmentSlot> ARMOR = EnumSet.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final class OptionalSlots {
        private static volatile Bridge bridge = connect();
    }

    private record Bridge(Method inventory, Method slots, Method stacks, Method renders, Method active) {}

    private static Bridge connect() {
        if (!ModList.get().isLoaded("curios")) return null;
        try {
            var api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            var handler = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            var group = Class.forName("top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler");
            Method active;
            try {
                active = group.getMethod("getActiveStates");
            } catch (NoSuchMethodException absent) {
                active = null;
            }
            return new Bridge(api.getMethod("getCuriosInventory", LivingEntity.class), handler.getMethod("getCurios"),
                    group.getMethod("getStacks"), group.getMethod("getRenders"), active);
        } catch (ReflectiveOperationException | LinkageError error) {
            failed(error);
            return null;
        }
    }

    private static void failed(Throwable error) {
        OptionalSlots.bridge = null;
        com.mojang.logging.LogUtils.getLogger().warn("Vitalis: Curios {}", error.toString());
    }

    static List<Outfit> equipped(LivingEntity player, boolean curios) {
        var result = new ArrayList<Outfit>();
        var api = curios ? OptionalSlots.bridge : null;
        if (api != null) {
            try {
                var inventory = (Optional<?>) api.inventory.invoke(null, player);
                if (inventory.isPresent()) {
                    var groups = (Map<?, ?>) api.slots.invoke(inventory.get());
                    for (var entry : groups.entrySet()) {
                        var group = entry.getValue();
                        var stacks = (IItemHandler) api.stacks.invoke(group);
                        var renders = (List<?>) api.renders.invoke(group);
                        var active = api.active == null ? List.of() : (List<?>) api.active.invoke(group);
                        for (int i = 0; i < stacks.getSlots(); i++) {
                            if (i < active.size() && Boolean.FALSE.equals(active.get(i))) continue;
                            add(result, stacks.getStackInSlot(i), null, (String) entry.getKey(),
                                    i >= renders.size() || Boolean.TRUE.equals(renders.get(i)));
                        }
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                failed(error);
            }
        }
        for (var slot : ARMOR) add(result, player.getItemBySlot(slot), slot, null, true);
        select(result);
        return result;
    }

    static void select(List<Outfit> result) {
        var occupied = new HashSet<String>();
        result.sort(java.util.Comparator.comparingInt(piece -> piece.curio == null ? 2 :
                piece.garment != null && !piece.curio.equals(piece.garment.slot) ? 1 : 0));
        result.removeIf(piece -> piece.garment != null && !piece.garment.biological()
                && !occupied.add(piece.garment.slot));
    }

    private static void add(List<Outfit> result, ItemStack stack, EquipmentSlot armor, String curio, boolean visible) {
        if (stack.isEmpty()) return;
        var garment = Garment.find(DebugMonitor.item(stack));
        if (garment != null && !garment.accepts(curio, armor)) return;
        for (var piece : result) if (piece.stack == stack) return;
        result.add(new Outfit(stack, armor, curio, visible, garment));
    }

    static boolean tagged(ItemStack stack, String tag) {
        return stack.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(tag)));
    }

    String slot() {
        return curio == null ? armor.getName() : "curios:" + curio;
    }
}

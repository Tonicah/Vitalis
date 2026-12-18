package es.tonicah.vitalis;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;

enum Garment {
    STRAW_HAT("head", EquipmentSlot.HEAD, 12),
    WOOL_HAT("head", EquipmentSlot.HEAD, 12),
    BASIC_MASK("face", EquipmentSlot.HEAD, 64),
    ADVANCED_MASK("face", EquipmentSlot.HEAD, 128),
    MOSQUITO_VEIL("face", EquipmentSlot.HEAD, 8),
    WOOL_SCARF("necklace", null, 12),
    BREATHABLE_JACKET("body", EquipmentSlot.CHEST, 20),
    WINTER_COAT("body", EquipmentSlot.CHEST, 20),
    RAINCOAT("body", EquipmentSlot.CHEST, 24),
    MOSQUITO_JACKET("body", EquipmentSlot.CHEST, 20),
    THERMAL_PANTS("legs", EquipmentSlot.LEGS, 20),
    RAIN_BOOTS("feet", EquipmentSlot.FEET, 32),
    WADERS("feet", EquipmentSlot.FEET, 32),
    BIO_SUIT("body", EquipmentSlot.CHEST, 256),
    BIO_LEGGINGS("legs", EquipmentSlot.LEGS, 256),
    BIO_BOOTS("feet", EquipmentSlot.FEET, 256);

    private static final Map<String, Garment> BY_ID = Arrays.stream(values())
            .collect(Collectors.toMap(g -> "vitalis:" + g.id, g -> g));
    final String id = name().toLowerCase(java.util.Locale.ROOT);
    final String slot;
    final EquipmentSlot vanilla;
    final int durability;

    Garment(String slot, EquipmentSlot vanilla, int durability) {
        this.slot = slot;
        this.vanilla = vanilla;
        this.durability = durability;
    }

    static Garment find(String id) {
        return BY_ID.get(id);
    }

    boolean biological() {
        return id.startsWith("bio_");
    }

    boolean accepts(String curio, EquipmentSlot armor) {
        if (curio == null) return armor != null && armor == vanilla;
        if (biological()) return false;
        return slot.equals(curio) || curio.equals("head") && (this == BASIC_MASK || this == ADVANCED_MASK);
    }

    Item create() {
        var properties = new Item.Properties().durability(durability);
        return vanilla == null ? new Item(properties) : new Wearable(properties, vanilla);
    }

    private static final class Wearable extends Item implements Equipable {
        private final EquipmentSlot slot;

        Wearable(Properties properties, EquipmentSlot slot) {
            super(properties);
            this.slot = slot;
        }

        @Override public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(
                net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player,
                net.minecraft.world.InteractionHand hand) {
            return swapWithEquipmentSlot(this, level, player, hand);
        }

        @Override public EquipmentSlot getEquipmentSlot() {
            return slot;
        }

        @Override public Holder<SoundEvent> getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }
    }
}

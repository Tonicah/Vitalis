package es.tonicah.vitalis;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("vitalis")
public class Vitalis {
    public Vitalis(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ClinicalItem.CONFIG);
        container.registerConfig(ModConfig.Type.SERVER, AcquisitionConfig.SPEC, "vitalis-acquisition.toml");
        container.registerConfig(ModConfig.Type.CLIENT, VisionSettings.SPEC, "vitalis-vision-client.toml");
        CaseEffect.register(bus);
        ColdParticles.register(bus);
        CaseSounds.register(bus);
        bus.addListener(GesturePayload::register);
        bus.addListener(VisionPayload::register);
        bus.addListener(DebugPayload::register);
        bus.addListener(ClothingPayload::register);
        NeoForge.EVENT_BUS.addListener(ClothingPayload::login);
        NeoForge.EVENT_BUS.addListener(VisionPayload::changeDimension);
        FaceState.register(bus);
        var blocks = DeferredRegister.createBlocks("vitalis");
        var items = DeferredRegister.createItems("vitalis");
        var microscope = blocks.register("microscope", () -> new Microscope());
        var scope = items.registerSimpleBlockItem("microscope", microscope);
        items.register("debug_monitor", DebugMonitor::new);
        items.register("chart", () -> new ClinicalItem(null));
        items.register("catalog", () -> new ClinicalItem(null, true));
        for (Condition condition : Condition.values()) {
            items.register("case_" + condition.id, () -> new ClinicalItem(condition));
        }
        for (var garment : Garment.values()) {
            if (!garment.id.startsWith("bio_")) items.register(garment.id, garment::create);
        }
        items.register("bio_suit", () -> new BioArmor(ArmorItem.Type.CHESTPLATE,
                new Item.Properties().durability(256)));
        items.register("bio_leggings", () -> new BioArmor(ArmorItem.Type.LEGGINGS,
                new Item.Properties().durability(256)));
        items.register("bio_boots", () -> new BioArmor(ArmorItem.Type.BOOTS,
                new Item.Properties().durability(256)));
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "vitalis");
        tabs.register("equipment", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.vitalis"))
                .icon(() -> scope.get().getDefaultInstance())
                .displayItems((params, output) -> items.getEntries().forEach(item -> {
                    String path = item.getId().getPath();
                    if (!path.startsWith("case_") || Condition.fromId(path.substring(5)).primary()) output.accept(item.get());
                }))
                .build());
        tabs.register(bus);
        NeoForge.EVENT_BUS.addListener(ClinicalItem::tick);
        NeoForge.EVENT_BUS.addListener(ClinicalItem::heal);
        NaturalDiseaseEvents.register();
        blocks.register(bus);
        items.register(bus);
    }

    private static final class BioArmor extends ArmorItem {
        BioArmor(ArmorItem.Type type, Item.Properties properties) {
            super(ArmorMaterials.LEATHER, type, properties);
        }

        @Override public net.minecraft.resources.ResourceLocation getArmorTexture(net.minecraft.world.item.ItemStack stack,
                net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot,
                net.minecraft.world.item.ArmorMaterial.Layer layer, boolean innerModel) {
            return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("vitalis", "textures/entity/blank.png");
        }
    }

    static final class Microscope extends Block {
        Microscope() {
            super(BlockBehaviour.Properties.of().strength(2).noOcclusion());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return Block.box(2, 0, 2, 14, 16, 14);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                  Player player, BlockHitResult hit) {
            if (level.isClientSide()) ScopeScreen.open();
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
    }
}

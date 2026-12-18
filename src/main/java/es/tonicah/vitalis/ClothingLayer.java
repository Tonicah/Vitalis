package es.tonicah.vitalis;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT)
final class ClothingLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("vitalis", "textures/entity/wardrobe.png");
    private record Piece(ModelPart anchor, ModelPart detail) {}
    private final Map<Garment, List<Piece>> pieces = new EnumMap<>(Garment.class);

    @SubscribeEvent
    static void attach(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new ClothingLayer(renderer, skin == net.minecraft.client.resources.PlayerSkin.Model.SLIM));
        }
    }

    private ClothingLayer(PlayerRenderer renderer, boolean slim) {
        super(renderer);
        var model = renderer.getModel();
        add(Garment.STRAW_HAT, model.head, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-7F, -7F, -7F, 14F, 1F, 14F)
                .texOffs(0, 0).addBox(-6F, -7.5F, -6F, 12F, 1F, 12F)
                .texOffs(0, 32).addBox(-5F, -8.5F, -5F, 10F, 1F, 10F)
                .texOffs(0, 0).addBox(-4.5F, -10.5F, -4.5F, 9F, 2F, 9F));
        add(Garment.WOOL_HAT, model.head, CubeListBuilder.create()
                .texOffs(0, 64).addBox(-5F, -9F, -5F, 10F, 3F, 10F)
                .texOffs(0, 96).addBox(-5.5F, -7F, -5.5F, 11F, 2F, 11F)
                .texOffs(0, 64).addBox(-4F, -10F, -4F, 8F, 1F, 8F)
                .texOffs(0, 64).addBox(-3F, -10.6F, -3F, 6F, 1F, 6F)
                .texOffs(0, 128).addBox(-2F, -13.5F, -2F, 4F, 3F, 4F)
                .texOffs(0, 128).addBox(-2.5F, -13F, -1F, 1F, 2F, 2F)
                .texOffs(0, 128).addBox(-1F, -13F, -2.5F, 2F, 2F, 1F)
                .texOffs(0, 128).addBox(1.5F, -13F, -1F, 1F, 2F, 2F)
                .texOffs(0, 128).addBox(-1F, -13F, 1.5F, 2F, 2F, 1F)
                .texOffs(0, 128).addBox(-1F, -14F, -1F, 2F, 1F, 2F));
        add(Garment.BASIC_MASK, model.head, CubeListBuilder.create()
                .texOffs(0, 192).addBox(-4.75F, -3.3F, -4.4F, 1F, 1F, 7F)
                .texOffs(0, 192).addBox(3.75F, -3.3F, -4.4F, 1F, 1F, 7F)
                .texOffs(0, 160).addBox(-3F, -3F, -5F, 6F, 3F, 1F)
                .texOffs(0, 192).addBox(-4F, -3F, -4.8F, 1F, 3F, 1F)
                .texOffs(0, 192).addBox(3F, -3F, -4.8F, 1F, 3F, 1F));
        add(Garment.ADVANCED_MASK, model.head, CubeListBuilder.create()
                .texOffs(0, 256).addBox(-4.75F, -3.3F, -4.4F, 1F, 1F, 7F)
                .texOffs(0, 256).addBox(3.75F, -3.3F, -4.4F, 1F, 1F, 7F)
                .texOffs(0, 256).addBox(-3F, -3F, -5.2F, 6F, 3F, 2F)
                .texOffs(0, 256).addBox(-1F, -4F, -5.3F, 2F, 2F, 2F)
                .texOffs(0, 224).addBox(-4F, -2.5F, -6F, 3F, 3F, 2F)
                .texOffs(0, 256).addBox(-3.5F, -2F, -6.3F, 2F, 2F, 1F)
                .texOffs(0, 576).addBox(-3F, -1.5F, -6.6F, 1F, 1F, 1F)
                .texOffs(0, 224).addBox(1F, -2.5F, -6F, 3F, 3F, 2F)
                .texOffs(0, 256).addBox(1.5F, -2F, -6.3F, 2F, 2F, 1F)
                .texOffs(0, 576).addBox(2F, -1.5F, -6.6F, 1F, 1F, 1F));
        add(Garment.MOSQUITO_VEIL, model.head, CubeListBuilder.create()
                .texOffs(0, 320).addBox(-4.5F, -9F, -4.5F, 9F, 3F, 9F)
                .texOffs(0, 640).addBox(-6F, -7F, -6F, 12F, 1F, 12F)
                .texOffs(0, 288).addBox(-5F, -6F, -5F, 10F, 7F, 10F)
                .texOffs(0, 320).addBox(-5.1F, 0F, -5.1F, 10F, 1F, 10F)
                .texOffs(0, 320).addBox(-5F, -6F, -5F, 1F, 7F, 1F)
                .texOffs(0, 320).addBox(-5F, -6F, 4F, 1F, 7F, 1F)
                .texOffs(0, 320).addBox(4F, -6F, -5F, 1F, 7F, 1F)
                .texOffs(0, 320).addBox(4F, -6F, 4F, 1F, 7F, 1F));
        add(Garment.WOOL_SCARF, model.body, CubeListBuilder.create()
                .texOffs(0, 384).addBox(-4.78F, -.8F, -4.18F, 9.56F, 2F, 8.36F)
                .texOffs(0, 352).addBox(-4.92F, .25F, -4.3F, 9.84F, 2F, 8.6F)
                .texOffs(0, 352).addBox(1F, 1F, -3.85F, 3F, 6F, 1F)
                .texOffs(0, 384).addBox(1F, 7F, -3.94F, 1F, 1F, 1F)
                .texOffs(0, 384).addBox(3F, 7F, -3.94F, 1F, 1F, 1F));
        add(Garment.BREATHABLE_JACKET, model.body, CubeListBuilder.create()
                .texOffs(0, 416).addBox(-4.58F, -.45F, -2.62F, 9.16F, 13.4F, 5.24F)
                .texOffs(0, 800).addBox(-0.5F, 0F, -3F, 1F, 12F, 1F)
                .texOffs(0, 416).addBox(-4F, 4F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 320).addBox(-4.1F, 4F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 320).addBox(-4.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 320).addBox(-3F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 416).addBox(1F, 4F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 320).addBox(0.9F, 4F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 320).addBox(1.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 320).addBox(1F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 800).addBox(-0.5F, 3F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 800).addBox(-0.5F, 6F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 800).addBox(-0.5F, 9F, -3.4F, 1F, 1F, 1F));
        sleeves(model, Garment.BREATHABLE_JACKET, slim, 416, 320);
        add(Garment.WINTER_COAT, model.body, CubeListBuilder.create()
                .texOffs(0, 480).addBox(-4.58F, -.45F, -2.62F, 9.16F, 13.4F, 5.24F)
                .texOffs(0, 512).addBox(-0.5F, 0F, -3F, 1F, 12F, 1F)
                .texOffs(0, 480).addBox(-4F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 448).addBox(-4.1F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 448).addBox(-4.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 448).addBox(-3F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 480).addBox(1F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 448).addBox(0.9F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 448).addBox(1.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 448).addBox(1F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 3F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 6F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 9F, -3.4F, 1F, 1F, 1F));
        sleeves(model, Garment.WINTER_COAT, slim, 480, 448);
        add(Garment.RAINCOAT, model.body, CubeListBuilder.create()
                .texOffs(0, 544).addBox(-4.58F, -.45F, -2.62F, 9.16F, 13.4F, 5.24F)
                .texOffs(0, 576).addBox(-0.5F, 0F, -3F, 1F, 12F, 1F)
                .texOffs(0, 544).addBox(-4.72F, -1.8F, 1F, 9.44F, 5F, 2.8F)
                .texOffs(0, 544).addBox(-4F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 544).addBox(-4.1F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 544).addBox(-4.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 544).addBox(-3F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 544).addBox(1F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 544).addBox(0.9F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 544).addBox(1.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 544).addBox(1F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 3F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 6F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 9F, -3.4F, 1F, 1F, 1F));
        sleeves(model, Garment.RAINCOAT, slim, 544, 544);
        add(Garment.MOSQUITO_JACKET, model.body, CubeListBuilder.create()
                .texOffs(0, 608).addBox(-4.58F, -.45F, -2.62F, 9.16F, 13.4F, 5.24F)
                .texOffs(0, 320).addBox(-0.5F, 0F, -3F, 1F, 12F, 1F)
                .texOffs(0, 608).addBox(-4F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 640).addBox(-4.1F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 640).addBox(-4.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 640).addBox(-3F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 608).addBox(1F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 640).addBox(0.9F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 640).addBox(1.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 640).addBox(1F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 3F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 6F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 9F, -3.4F, 1F, 1F, 1F));
        sleeves(model, Garment.MOSQUITO_JACKET, slim, 608, 640);
        legs(model, Garment.THERMAL_PANTS);
        legs(model, Garment.RAIN_BOOTS);
        legs(model, Garment.WADERS);
        add(Garment.BIO_SUIT, model.body, CubeListBuilder.create()
                .texOffs(0, 544).addBox(-4.58F, -.45F, -2.62F, 9.16F, 13.4F, 5.24F)
                .texOffs(0, 576).addBox(-0.5F, 0F, -3F, 1F, 12F, 1F)
                .texOffs(0, 544).addBox(-4F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 896).addBox(-4.1F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 896).addBox(-4.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 896).addBox(-3F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 544).addBox(1F, 8F, -3.1F, 3F, 3F, 1F)
                .texOffs(0, 896).addBox(0.9F, 8F, -3.3F, 3.2F, 1F, 1F)
                .texOffs(0, 896).addBox(1.6F, -.68F, -3.2F, 3F, 2F, 6F)
                .texOffs(0, 896).addBox(1F, 0.6F, -3.3F, 2F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 3F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 6F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 256).addBox(-0.5F, 9F, -3.4F, 1F, 1F, 1F)
                .texOffs(0, 576).addBox(-4.7F, 8F, -3.5F, 9.4F, 1F, 6.3F));
        sleeves(model, Garment.BIO_SUIT, slim, 544, 896);
        add(Garment.BIO_SUIT, model.head, CubeListBuilder.create()
                .texOffs(0, 544).addBox(-5.06F, -9.06F, -5.06F, 10.12F, 9.68F, 10.12F)
                .texOffs(0, 576).addBox(-4.5F, -7.5F, -5.4F, 9F, 6F, 1F)
                .texOffs(0, 832).addBox(-4F, -7F, -5.6F, 8F, 5F, 1F)
                .texOffs(0, 864).addBox(-2F, -5F, -5.7F, 2F, 1F, 1F)
                .texOffs(0, 864).addBox(-1F, -6F, -5.7F, 2F, 1F, 1F)
                .texOffs(0, 864).addBox(0F, -7F, -5.7F, 2F, 1F, 1F)
                .texOffs(0, 224).addBox(-2F, -2.5F, -6F, 4F, 3F, 2F));
        legs(model, Garment.BIO_LEGGINGS);
        legs(model, Garment.BIO_BOOTS);
    }

    private void legs(PlayerModel<?> model, Garment garment) {
        add(garment, model.leftLeg, cubes(ClothingGeometry.leg(garment, true)));
        add(garment, model.rightLeg, cubes(ClothingGeometry.leg(garment, false)));
    }

    private void sleeves(PlayerModel<?> model, Garment garment, boolean slim, int fabric, int trim) {
        boolean shortSleeve = garment == Garment.BREATHABLE_JACKET;
        boolean gloves = garment == Garment.BIO_SUIT;
        add(garment, model.leftArm, cubes(ClothingGeometry.sleeve(slim, true, fabric, trim, shortSleeve, gloves)));
        add(garment, model.rightArm, cubes(ClothingGeometry.sleeve(slim, false, fabric, trim, shortSleeve, gloves)));
    }

    private static CubeListBuilder cubes(List<ClothingGeometry.Box> boxes) {
        var builder = CubeListBuilder.create();
        for (var box : boxes) {
            builder.texOffs(0, box.row()).addBox(box.x(), box.y(), box.z(), box.width(), box.height(), box.depth());
        }
        return builder;
    }

    private void add(Garment garment, ModelPart anchor, CubeListBuilder cubes) {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cloth", cubes, PartPose.ZERO);
        var detail = LayerDefinition.create(mesh, 64, 1024).bakeRoot().getChild("cloth");
        pieces.computeIfAbsent(garment, key -> new ArrayList<>()).add(new Piece(anchor, detail));
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                 float stride, float speed, float partial, float age, float yaw, float pitch) {
        if (player.isInvisible() || player.isSpectator()) return;
        for (var item : Outfit.equipped(player, true)) {
            if (!item.visible() || item.garment() == null) continue;
            for (var piece : pieces.get(item.garment())) {
                pose.pushPose();
                piece.anchor.translateAndRotate(pose);
                piece.detail.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                        OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }
}

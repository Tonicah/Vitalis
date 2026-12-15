package es.tonicah.vitalis;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class FaceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation ATLAS =
            ResourceLocation.fromNamespaceAndPath("vitalis", "textures/entity/faces.png");

    private FaceLayer(PlayerRenderer renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) renderer.addLayer(new FaceLayer(renderer));
        }
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float swing, float amount, float partialTick, float age, float yaw, float pitch) {
        var head = getParentModel().head;
        if (!head.visible || player.isInvisible() || player.isSpectator()) return;
        var attr = player.getAttribute(FaceState.FRAME);
        if (attr == null) return;
        int index = (int) attr.getValue() - 1;
        if (index < 0 || index >= FacePattern.ROWS * FacePattern.COLUMNS) return;

        int col = index % FacePattern.COLUMNS;
        int variant = Math.floorMod(player.getUUID().hashCode(), FacePattern.VARIANTS);
        int row = index / FacePattern.COLUMNS + variant * FacePattern.ROWS;
        float rows = FacePattern.ROWS * FacePattern.VARIANTS;
        float u0 = (float) col / FacePattern.COLUMNS, u1 = (float) (col + 1) / FacePattern.COLUMNS;
        float v0 = row / rows, v1 = (row + 1) / rows;

        stack.pushPose();
        head.translateAndRotate(stack);
        var pose = stack.last();
        var out = buffers.getBuffer(RenderType.entityTranslucent(ATLAS));
        vertex(out, pose, light, -.25f, -.5f, u0, v0);
        vertex(out, pose, light, -.25f, 0, u0, v1);
        vertex(out, pose, light, .25f, 0, u1, v1);
        vertex(out, pose, light, .25f, -.5f, u1, v0);
        stack.popPose();
    }

    // Only the front plane, just above the skin and below the outer hat layer.
    private static void vertex(VertexConsumer out, PoseStack.Pose pose, int light, float x, float y, float u, float v) {
        out.addVertex(pose.pose(), x, y, -.252f).setColor(0xFFFFFFFF).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, -1);
    }
}

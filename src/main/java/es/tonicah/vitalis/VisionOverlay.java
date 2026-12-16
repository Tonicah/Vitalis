package es.tonicah.vitalis;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT)
final class VisionOverlay {
    private static final ResourceLocation LAYER = id("symptom_vision");
    private static final ResourceLocation DROP = id("textures/gui/sweat_drop.png");
    private static final ResourceLocation IRRITATION = id("textures/gui/eye_irritation.png");
    private static final float[] DROP_X = {.10f, .86f, .94f};
    private static final float[] DROP_Y = {.05f, .10f, .24f};
    private static LocalPlayer player;
    private static int interval, episode;
    private static LocalPlayer overridden;
    private static float original, previous;
    private static float fever, irritation, darkness;
    private static float previousFever, previousIrritation, previousDarkness;

    @EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Layers {
        @SubscribeEvent
        static void register(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, LAYER, VisionOverlay::draw);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("vitalis", path);
    }

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        var current = Minecraft.getInstance().player;
        if (current != player) {
            player = current;
            fever = irritation = darkness = 0;
            interval = episode = 0;
        }
        var target = current == null || !current.isAlive() ? VisionProfile.CLEAR : VisionPayload.received(current);
        if (Minecraft.getInstance().isPaused()) return;
        if (target.dizziness() == 0) {
            interval = episode = 0;
        } else if (episode > 0) {
            episode--;
        } else if (++interval >= 20 * (42 - 6 * target.dizziness())) {
            episode = 80;
            interval = 0;
        }
        previousFever = fever;
        previousIrritation = irritation;
        previousDarkness = darkness;
        fever = approach(fever, target.fever() / 4f);
        irritation = approach(irritation, target.irritation() / 4f);
        darkness = approach(darkness, target.darkness() / 100f);
    }

    @SubscribeEvent
    static void beforeFrame(RenderFrameEvent.Pre event) {
        var client = Minecraft.getInstance();
        if (episode == 0 || !firstPerson(client) || client.screen != null
                || client.options.screenEffectScale().get() <= 0) return;
        float wave = Mth.sin((80.5f - episode) * Mth.PI / 80);
        float strength = .48f * wave * VisionSettings.INTENSITY.get().floatValue();
        overridden = player;
        original = player.spinningEffectIntensity;
        previous = player.oSpinningEffectIntensity;
        player.spinningEffectIntensity = Math.max(original, strength);
        player.oSpinningEffectIntensity = Math.max(previous, strength);
    }

    @SubscribeEvent
    static void afterFrame(RenderFrameEvent.Post event) {
        if (overridden == null) return;
        overridden.spinningEffectIntensity = original;
        overridden.oSpinningEffectIntensity = previous;
        overridden = null;
    }

    private static float approach(float current, float target) {
        return current + Mth.clamp(target - current, -.025f, .025f);
    }

    private static boolean firstPerson(Minecraft client) {
        return player != null && client.player == player && player.isAlive() && !player.isSpectator()
                && client.getCameraEntity() == player && client.options.getCameraType().isFirstPerson()
                && VisionSettings.INTENSITY.get() > 0;
    }

    private static void draw(GuiGraphics graphics, DeltaTracker time) {
        var client = Minecraft.getInstance();
        if (!firstPerson(client) || client.options.hideGui || client.screen != null) return;
        float partial = time.getGameTimeDeltaPartialTick(false);
        float preference = VisionSettings.INTENSITY.get().floatValue();
        float sweat = Mth.lerp(partial, previousFever, fever) * preference;
        float eyes = Mth.lerp(partial, previousIrritation, irritation) * preference;
        if (sweat <= 0 && eyes <= 0) return;
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (eyes > 0) {
            graphics.setColor(1, 1, 1, Mth.sqrt(eyes) * .94f);
            int half = width / 2;
            int extra = width / 12;
            int bottom = height - 26;
            graphics.enableScissor(0, 0, half - 14, bottom);
            graphics.blit(IRRITATION, 0, 0, width + extra, height, 0f, 0f, 64, 64, 64, 64);
            graphics.disableScissor();
            graphics.enableScissor(half + 14, 0, width, bottom);
            graphics.blit(IRRITATION, -extra, 0, width + extra, height, 0f, 0f, 64, 64, 64, 64);
            graphics.disableScissor();
        }
        if (sweat > 0) {
            int tick = player.tickCount % 100;
            for (int i = 0; i < DROP_X.length; i++) {
                float cycle = ((tick + 31 * i) % 100 + partial) / 100;
                if (cycle >= .65f) continue;
                float slide = cycle / .65f;
                float alpha = Math.min(1, Math.min(slide, 1 - slide) * 5);
                int size = Mth.clamp(width / (i == 1 ? 24 : 20), 8, 22);
                graphics.setColor(1, 1, 1, Mth.sqrt(sweat) * alpha);
                graphics.blit(DROP, (int) (width * DROP_X[i]), (int) (height * (DROP_Y[i] + .24f * slide)),
                        size, size * 2, 0f, 0f, 8, 16, 8, 16);
            }
        }
        graphics.setColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
    }

    private static float fogStrength(ViewportEvent event) {
        var client = Minecraft.getInstance();
        if (!firstPerson(client) || event.getCamera().getFluidInCamera() != FogType.NONE
                || player.hasEffect(MobEffects.BLINDNESS) || player.hasEffect(MobEffects.DARKNESS)) return 0;
        return Mth.lerp((float) event.getPartialTick(), previousDarkness, darkness)
                * VisionSettings.INTENSITY.get().floatValue();
    }

    @SubscribeEvent
    static void fogRange(ViewportEvent.RenderFog event) {
        if (event.isCanceled()) return;
        float strength = fogStrength(event);
        float far = event.getFarPlaneDistance();
        if (strength <= 0 || far <= 0) return;
        event.setNearPlaneDistance(event.getNearPlaneDistance() * (1 - strength));
        event.setFarPlaneDistance(far * (1 - strength));
        event.setCanceled(true);
    }

    @SubscribeEvent
    static void fogColor(ViewportEvent.ComputeFogColor event) {
        float strength = fogStrength(event);
        if (strength <= 0) return;
        event.setRed(Mth.lerp(strength, event.getRed(), .045f));
        event.setGreen(Mth.lerp(strength, event.getGreen(), .054f));
        event.setBlue(Mth.lerp(strength, event.getBlue(), .062f));
    }
}

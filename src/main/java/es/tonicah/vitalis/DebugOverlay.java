package es.tonicah.vitalis;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class DebugOverlay {
    private static final List<FormattedCharSequence> lines = new ArrayList<>();
    private static DebugPayload last;
    private static int width, page, lastTick;
    private static boolean pressed;

    @SubscribeEvent
    static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("vitalis", "debug_monitor"), DebugOverlay::draw);
    }

    private static void draw(GuiGraphics graphics, DeltaTracker time) {
        var client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui || client.screen != null) return;
        var packet = DebugPayload.received(client.player);
        if (packet == null || packet.text().isEmpty()) {
            last = null;
            return;
        }
        int panel = Math.min(290, graphics.guiWidth() / 2 - 12);
        if (packet != last || panel != width) {
            if (last == null) page = 0;
            last = packet;
            width = panel;
            lastTick = client.player.tickCount;
            lines.clear();
            for (String line : packet.text().split("\n")) {
                lines.addAll(client.font.split(Component.literal(line), width - 8));
            }
        }
        if (client.player.tickCount - lastTick > 60) return;
        int rows = Math.max(1, (graphics.guiHeight() - 48) / 10);
        int pages = Math.max(1, (lines.size() + rows - 1) / rows);
        long window = client.getWindow().getWindow();
        boolean next = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_PAGE_DOWN) == GLFW.GLFW_PRESS;
        boolean back = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_PAGE_UP) == GLFW.GLFW_PRESS;
        if (!pressed && (next || back)) page += next ? 1 : -1;
        pressed = next || back;
        page = Math.floorMod(page, pages);
        int count = Math.min(rows, lines.size() - page * rows);
        graphics.fill(2, 3, width + 2, 20 + count * 10, 0xC0101924);
        graphics.drawString(client.font, "DEBUG " + (page + 1) + "/" + pages + "  Re/Av Pág", 6, 6, 0xFF88DCFF);
        for (int i = 0; i < count; i++) {
            graphics.drawString(client.font, lines.get(page * rows + i), 6, 18 + i * 10, 0xFF90CCFF);
        }
    }
}

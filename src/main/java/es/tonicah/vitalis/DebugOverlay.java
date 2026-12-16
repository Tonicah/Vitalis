package es.tonicah.vitalis;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class DebugOverlay {
    private record Row(FormattedCharSequence text, float progress) {}

    private static final String[] TITLES = {"General", "Riesgos", "Enfermedades", "Sorteos"};
    private static final KeyMapping PREV = key("previous_section", GLFW.GLFW_KEY_HOME);
    private static final KeyMapping NEXT = key("next_section", GLFW.GLFW_KEY_END);
    private static final KeyMapping UP = key("previous_page", GLFW.GLFW_KEY_PAGE_UP);
    private static final KeyMapping DOWN = key("next_page", GLFW.GLFW_KEY_PAGE_DOWN);
    private static final List<Row> lines = new ArrayList<>();
    private static final String CONDITIONS = java.util.Arrays.stream(Condition.values()).map(c -> c.id)
            .collect(java.util.stream.Collectors.joining("|"));
    private static final Pattern TOKENS = Pattern.compile("§.|\\b(" + CONDITIONS
            + "|Complicación|agravamiento|Ninguna|asintomática|incubación|activa|activo|bajo|Negativa|moderado|Omitida"
            + "|alto|crítico|Positiva|N/D|desactivada|inactiva|pausada)\\b|\\d+(?:[.:,]\\d+)*(?:E[+-]?\\d+)?%?");
    private static DebugPayload last;
    private static int width, page, lastTick, section;
    private static String content;

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.vitalis." + name, code, "key.categories.vitalis");
    }

    @SubscribeEvent
    static void keys(RegisterKeyMappingsEvent event) {
        event.register(PREV);
        event.register(NEXT);
        event.register(UP);
        event.register(DOWN);
    }

    @SubscribeEvent
    static void register(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("vitalis", "debug_monitor"), DebugOverlay::draw);
    }

    private static Component styled(String line) {
        boolean heading = line.startsWith("# ");
        var result = Component.empty();
        if (heading) {
            line = "— " + line.substring(2);
            result.withStyle(style -> style.withColor(0xFFCE86));
        }
        if (line.endsWith("Inmunidades: Ninguna") || line.contains("Omitida")) result.withStyle(style -> style.withColor(0x999EA9));
        var matcher = TOKENS.matcher(line);
        int start = 0;
        while (matcher.find()) {
            if (start < matcher.start()) result.append(line.substring(start, matcher.start()));
            String word = matcher.group();
            start = matcher.end();
            if (word.startsWith("§")) continue;
            int color = switch (word) {
                case "activa", "activo", "bajo", "Negativa" -> 0x7BE39D;
                case "moderado" -> 0xFFE077;
                case "alto" -> 0xFF933C;
                case "crítico", "Positiva" -> 0xFF6464;
                case "Omitida", "Ninguna", "desactivada", "pausada", "inactiva", "N/D" -> 0x999EA9;
                default -> Character.isDigit(word.charAt(0)) ? 0x75CAFF : 0xD5A2FF;
            };
            result.append(Component.literal(word).withStyle(style -> style.withColor(color)));
        }
        return result.append(line.substring(start));
    }

    private static void layout(Minecraft client, String body) {
        lines.clear();
        content = body;
        for (String line : body.split("\n")) {
            int tab = line.indexOf('\t');
            String label = tab < 0 ? line : line.substring(0, tab);
            for (var part : client.font.split(styled(label), width - 12)) lines.add(new Row(part, -1));
            if (tab >= 0) {
                String[] ratio = line.substring(tab + 1).split("/");
                float progress = Float.parseFloat(ratio[0]) / Float.parseFloat(ratio[1]);
                lines.add(new Row(null, Math.clamp(progress, 0f, 1f)));
            }
        }
        if (lines.isEmpty()) lines.add(new Row(styled("N/D").getVisualOrderText(), -1));
    }

    @EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT)
    static final class ScreenLayer {
        @SubscribeEvent
        static void afterScreen(ScreenEvent.Render.Post event) {
            var client = Minecraft.getInstance();
            var screen = event.getScreen();
            if (screen != client.screen || !(screen instanceof ChatScreen || screen instanceof PauseScreen
                    || screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) return;
            render(client, event.getGuiGraphics(), 0, 0, 400);
        }
    }

    private static void draw(GuiGraphics graphics, DeltaTracker time) {
        var client = Minecraft.getInstance();
        if (client.screen != null) return;
        int move = (NEXT.consumeClick() ? 1 : 0) - (PREV.consumeClick() ? 1 : 0);
        int scroll = (DOWN.consumeClick() ? 1 : 0) - (UP.consumeClick() ? 1 : 0);
        render(client, graphics, move, scroll, 0);
    }

    private static void render(Minecraft client, GuiGraphics graphics, int move, int scroll, int depth) {
        if (client.player == null || client.options.hideGui) return;
        var packet = DebugPayload.received(client.player);
        if (packet == null) {
            last = null;
            return;
        }
        boolean update = last != packet;
        if (update) {
            if (last == null) page = 0;
            last = packet;
            lastTick = client.player.tickCount;
        }
        if (client.player.tickCount - lastTick > 60) return;
        if (move != 0) {
            section = Math.floorMod(section + move, TITLES.length);
            page = 0;
        }
        float scale = (float) (VisionSettings.SCALE.get() * 2 / client.getWindow().getGuiScale());
        scale = Math.min(scale, Math.min(graphics.guiWidth() / 320f, graphics.guiHeight() / 140f));
        int available = (int) (graphics.guiHeight() / scale);
        int panel = Math.min(228, (int) (graphics.guiWidth() / scale * .46));
        if (update || move != 0 || width != panel) {
            String[] sections = packet.text().split("\f", -1);
            String body = section < sections.length ? sections[section] : "";
            if (width != panel || !body.equals(content)) {
                width = panel;
                layout(client, body);
            }
        }
        int rows = Math.clamp((available - 48) / 10, 1, 40);
        int pages = (lines.size() + rows - 1) / rows;
        page = Math.floorMod(page + scroll, pages);
        int count = Math.min(rows, lines.size() - page * rows);
        int height = 22 + count * 10;
        int alpha = (int) Math.round(255 * VisionSettings.OPACITY.get());
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate((graphics.guiWidth() - width * scale) * VisionSettings.X.get(),
                (graphics.guiHeight() - height * scale) * VisionSettings.Y.get(), depth);
        pose.scale(scale, scale, 1);
        graphics.fill(0, 0, width, height, alpha << 24 | 0x101923);
        graphics.fill(0, 0, width, 15, alpha << 24 | 0x473326);
        graphics.fill(0, 15, width, 16, 0xFFCF9155);
        graphics.drawString(client.font, TITLES[section], 5, 4, 0xFFFFCE86);
        String label = (page + 1) + "/" + pages;
        graphics.drawString(client.font, label, width - 6 - client.font.width(label), 4, 0xFF75CAFF);
        for (int i = 0; i < count; i++) {
            var row = lines.get(page * rows + i);
            int y = 19 + i * 10;
            if (row.text != null) {
                graphics.drawString(client.font, row.text, 6, y, 0xFFFFFFFF);
            } else {
                graphics.fill(6, y + 1, width - 6, y + 6, 0xFF48505A);
                graphics.fill(6, y + 1, 6 + Math.round((width - 12) * row.progress), y + 6,
                        section == 1 ? 0xFF65BEEC : 0xFFBC89EA);
            }
        }
        pose.popPose();
    }
}

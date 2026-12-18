package es.tonicah.vitalis;

import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;

final class DebugLine {
    private static final Pattern TOKENS = Pattern.compile("§.|~((?:effect|debug|phase)\\.vitalis\\.[a-z0-9_]+)~|\\d+(?:[.:,]\\d+)*(?:E[+-]?\\d+)?%?");

    static Component styled(String line) {
        var result = Component.empty();
        if (line.startsWith("# ")) {
            line = "— " + line.substring(2);
            result.withStyle(style -> style.withColor(0xFFCE86));
        }
        boolean resolved = line.contains(DebugText.label("resolved_complication"));
        if (resolved || line.contains(DebugText.label("skipped"))) result.withStyle(style -> style.withColor(0x999EA9));
        if (!resolved && line.startsWith(DebugText.label("complication") + ": ")) result.withStyle(style -> style.withColor(0xD5A2FF));
        var matcher = TOKENS.matcher(line);
        int start = 0;
        while (matcher.find()) {
            if (start < matcher.start()) result.append(line.substring(start, matcher.start()));
            start = matcher.end();
            if (matcher.group().startsWith("§")) continue;
            String key = matcher.group(1);
            var part = key == null ? Component.literal(matcher.group()) : Component.translatable(key);
            int color = resolved ? 0x999EA9 : key == null ? 0x75CAFF : color(key);
            if (color != 0) part.withStyle(style -> style.withColor(color));
            result.append(part);
        }
        if (start < line.length()) result.append(line.substring(start));
        return result;
    }

    private static int color(String key) {
        return switch (key) {
            case "debug.vitalis.enabled", "debug.vitalis.active", "debug.vitalis.low", "debug.vitalis.negative" -> 0x7BE39D;
            case "debug.vitalis.medium" -> 0xFFE077;
            case "debug.vitalis.high" -> 0xFF933C;
            case "debug.vitalis.critical", "debug.vitalis.positive" -> 0xFF6464;
            case "debug.vitalis.skipped", "debug.vitalis.none", "debug.vitalis.disabled",
                    "debug.vitalis.paused", "debug.vitalis.na", "debug.vitalis.off" -> 0x999EA9;
            case "debug.vitalis.complication", "debug.vitalis.worse", "debug.vitalis.asymptomatic",
                    "debug.vitalis.incubating" -> 0xD5A2FF;
            default -> key.startsWith("effect.vitalis.") ? 0xD5A2FF : 0;
        };
    }
}

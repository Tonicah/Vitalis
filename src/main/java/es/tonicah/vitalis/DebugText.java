package es.tonicah.vitalis;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class DebugText {
    static String token(String key) {
        return "~" + key + "~";
    }

    static String label(String name) {
        return "~debug.vitalis." + name + "~";
    }

    static String disease(String id) {
        return token("effect.vitalis." + id);
    }

    static String bounded(StringBuilder out) {
        if (out.length() <= 32000) return out.toString();
        int end = out.lastIndexOf("\n", 32000);
        return end < 0 ? label("na") : out.substring(0, end);
    }

    static String elapsed(long start, long now, long end) {
        long duration = Math.max(1, end - start);
        return Math.clamp(now - start, 0L, duration) + "/" + duration;
    }

    static String integration(boolean installed, boolean enabled, boolean available, String detail) {
        if (!installed) return label("missing");
        if (!enabled) return label("config_off");
        if (!available) return label("error");
        return label("active") + " · " + detail;
    }

    static String foodRisk(double chance) {
        return chance >= .15 ? label("critical") : chance >= .05 ? label("high")
                : chance >= .02 ? label("medium") : label("low");
    }

    static String complication(String id, boolean resolved) {
        return label(resolved ? "resolved_complication" : "complication") + ": " + disease(id);
    }

    static String number(double value) {
        return BigDecimal.valueOf(value).round(new java.math.MathContext(5)).stripTrailingZeros().toPlainString();
    }

    static String percent(double value) {
        if (value > 0 && value < .000001) return "<0,0001%";
        return BigDecimal.valueOf(value).movePointRight(2).setScale(4, RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }

    static String boundary(double value, double draw) {
        if (value != draw && !percent(value).equals(percent(draw))) return percent(value);
        return BigDecimal.valueOf(value).movePointRight(2).stripTrailingZeros().toPlainString().replace('.', ',') + "%";
    }

    static String interval(double start, double end, double cut, double draw) {
        String range = "\n" + label("range") + " [" + boundary(start, draw) + " – " + boundary(end, draw)
                + ")\n" + label("cut") + ": " + boundary(cut, draw);
        String rounded = percent(draw);
        if (rounded.equals(percent(start)) || rounded.equals(percent(end)) || rounded.equals(percent(cut))) {
            range += "\n" + label("precise") + ": " + boundary(draw, draw);
        }
        return range;
    }
}

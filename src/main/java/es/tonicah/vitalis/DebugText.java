package es.tonicah.vitalis;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class DebugText {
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
        String range = "\nIntervalo [" + boundary(start, draw) + " – " + boundary(end, draw)
                + ")\nCorte con equipo: " + boundary(cut, draw);
        String rounded = percent(draw);
        if (rounded.equals(percent(start)) || rounded.equals(percent(end)) || rounded.equals(percent(cut))) {
            range += "\nAzar preciso: " + boundary(draw, draw);
        }
        return range;
    }
}

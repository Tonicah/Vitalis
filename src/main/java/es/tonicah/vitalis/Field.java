package es.tonicah.vitalis;

import java.util.Random;

final class Field {
    static final int COUNT = 21;
    static final double[] ZOOM = {0.4, 1, 4};
    final double[] x = new double[COUNT], y = new double[COUNT];
    final int[] shape = new int[COUNT];
    int zoom = 1;
    double panX, panY;

    Field(Random random) {
        // Jitter a sunflower spiral and rotate the entire slide for each round.
        double angle = random.nextDouble() * Math.TAU;
        for (int i = 0; i < COUNT; i++) {
            double r = Math.sqrt(i + .35) * 17.5;
            double a = angle + i * 2.399963;
            x[i] = r * Math.cos(a) + random.nextDouble(-2,2);
            y[i] = r * Math.sin(a) + random.nextDouble(-2,2);
            shape[i] = random.nextInt(6);
        }
    }

    void center() { panX = panY = 0; }
    void move(double dx, double dy) {
        panX = Math.clamp(panX + dx / ZOOM[zoom], -85, 85);
        panY = Math.clamp(panY + dy / ZOOM[zoom], -85, 85);
    }
    double u(int i, double t) {
        return (x[i] + panX + 2.7 * Math.sin(i*3 + t*.58)) * ZOOM[zoom];
    }
    double v(int i, double t) {
        return (y[i] + panY + 2.7 * Math.cos(i*5 + t*.44)) * ZOOM[zoom];
    }
    int pick(double dx, double dy, double t) {
        int result = -1;
        double best = Math.max(5, 10 * ZOOM[zoom]);
        if (Math.hypot(dx,dy) > 93) return -1;
        for (int i=0; i<COUNT; i++) {
            double d = Math.hypot(dx-u(i,t),dy-v(i,t));
            if (d < best) { result = i; best = d; }
        }
        return result;
    }
}

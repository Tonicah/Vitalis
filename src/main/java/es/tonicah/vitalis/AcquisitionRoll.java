package es.tonicah.vitalis;

final class AcquisitionRoll {
    record Outcome(int index, boolean prevented) {}

    static int choose(double draw, double[] weights) {
        return protectedOutcome(draw, weights, weights).index();
    }

    static Outcome protectedOutcome(double draw, double[] baseline, double[] reduced) {
        double total = 0;
        for (double weight : baseline) total += weight;
        double point = draw * Math.max(1, total);
        for (int i = 0; i < baseline.length; i++) {
            if (point < baseline[i]) return new Outcome(i, point >= reduced[i]);
            point -= baseline[i];
        }
        return new Outcome(-1, false);
    }

    static int density(int count) {
        if (count <= 1) return 0;
        if (count <= 5) return 1;
        if (count <= 10) return 2;
        if (count <= 20) return 3;
        if (count <= 30) return 4;
        if (count <= 50) return 5;
        return 6;
    }

    static int activity(int blocks) {
        if (blocks == 0) return 0;
        if (blocks <= 20) return 1;
        if (blocks <= 60) return 2;
        return 3;
    }

    static int depth(int y) {
        if (y > 32) return 0;
        if (y > 0) return 1;
        if (y > -32) return 2;
        if (y > -48) return 3;
        return 4;
    }
}

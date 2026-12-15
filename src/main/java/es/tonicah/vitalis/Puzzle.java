package es.tonicah.vitalis;

import java.util.*;

final class Puzzle {
    static final int GOAL = 3;
    final List<Integer> targets = new ArrayList<>();
    final Set<Integer> found = new HashSet<>();
    final int plane;
    int focus = 0;

    Puzzle(Random rng) {
        plane = 2 + rng.nextInt(7);
        while (targets.size() < GOAL) {
            int slot = rng.nextInt(Field.COUNT);
            if (!targets.contains(slot)) targets.add(slot);
        }
    }

    void adjust(int delta) {
        focus = Math.clamp(focus + delta, 0, 10);
    }

    boolean sharp() { return focus == plane; }
    boolean solved() { return found.size() == GOAL; }
    boolean mark(int slot) {
        return sharp() && targets.contains(slot) && found.add(slot);
    }
}

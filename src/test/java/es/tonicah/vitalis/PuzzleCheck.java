package es.tonicah.vitalis;

import java.util.Random;

public class PuzzleCheck {
    @org.junit.jupiter.api.Test
    void solvesThousandPuzzles() {
        for (int seed = 0; seed < 1000; seed++) {
            Puzzle p = new Puzzle(new Random(seed));
            p.adjust(-1);
            if (p.focus != 0 || p.mark(p.targets.getFirst())) throw new AssertionError();
            p.adjust(20);
            if (p.focus != 10) throw new AssertionError();
            p.adjust(p.plane - 10);
            for (int i=0; i<21; i++) {
                if (p.mark(i) != p.targets.contains(i) || p.mark(i)) throw new AssertionError();
            }
            if (!p.solved()) throw new AssertionError();
        }
        System.out.println("1000 puzzles OK");
    }
}

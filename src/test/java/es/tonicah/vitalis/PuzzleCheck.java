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

    @org.junit.jupiter.api.Test
    void fieldAndLens() {
        for(int seed=0;seed<100;seed++) {
            Field f=new Field(new Random(seed));
            for(int i=0;i<Field.COUNT;i++) {
                double x=f.u(i,seed),y=f.v(i,seed);
                if(f.pick(x,y,seed)!=i) throw new AssertionError();
                f.zoom=2;
                f.move(-4*x,-4*y);
                if(f.pick(0,0,seed)!=i) throw new AssertionError();
                f.center();
                f.zoom=1;
            }
            if(f.pick(95,0,0)!=-1) throw new AssertionError();
        }
        if(Optics.pixel(0,0)!=0 || Optics.pixel(112,112)==0) throw new AssertionError();
    }
}

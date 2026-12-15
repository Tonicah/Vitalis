package es.tonicah.vitalis;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class ScopeScreen extends Screen {
    private Puzzle puzzle = new Puzzle(new Random());
    private final int[] xs = new int[21], ys = new int[21];

    private ScopeScreen() { super(Component.literal("Vitalis")); }
    static void open() { Minecraft.getInstance().setScreen(new ScopeScreen()); }
    @Override public boolean isPauseScreen() { return false; }

    private void disk(GuiGraphics g, int x, int y, int r, int color) {
        for (int j = -r; j <= r; j++) {
            int w = (int)Math.sqrt(r*r - j*j);
            g.fill(x-w, y+j, x+w+1, y+j+1, color);
        }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        int cx = width/2, cy = height/2;
        g.fill(0,0,width,height,0xf207101e);
        g.drawCenteredString(font,"VITALIS   /   Muestra de Sculk",cx,cy-107,0xff85f6df);
        disk(g,cx,cy,81,0xff456574);
        disk(g,cx,cy,78,0xff091621);
        disk(g,cx,cy,74,0xff113441);
        double t = (System.nanoTime()%1000000000000L)/1e9;
        int i = 0;
        for (int row=-2; row<=2; row++) {
            for (int col=-2; col<=2; col++) {
                if (row*row+col*col>5) continue;
                int x = xs[i] = cx+col*26+(int)(3*Math.sin(t+i));
                int y = ys[i] = cy+row*26+(int)(3*Math.cos(t*0.8+i*3));
                boolean marked = puzzle.found.contains(i);
                int blur = Math.min(5,Math.abs(puzzle.focus-puzzle.plane));
                disk(g,x,y,8+blur,marked?0xfffcdb85:blur>0?0xff245563:0xff68dcc9);
                disk(g,x,y,6,0xff1a4553);
                if (puzzle.sharp()) {
                    disk(g,x-2,y,2,0xffa4fff2);
                    if (puzzle.targets.contains(i)) disk(g,x+3,y-1,2,0xfffcdb85);
                }
                i++;
            }
        }
        g.drawCenteredString(font,"Enfoque "+puzzle.focus+"/10   |   "+puzzle.found.size()+"/3",cx,cy+86,0xff85f6df);
        String hint = puzzle.solved() ? "¡Completado! Clic para repetir" :
            puzzle.sharp() ? "Marca las figuras con dos puntos" : "Rueda para enfocar hasta ver los puntos";
        g.drawCenteredString(font,hint,cx,cy+100,0xffffffff);
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        puzzle.adjust((int)Math.signum(dy));
        return true;
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return false;
        if (puzzle.solved()) puzzle = new Puzzle(new Random());
        else for (int i=0; i<21; i++)
            if (Math.hypot(x-xs[i],y-ys[i]) <= 9) puzzle.mark(i);
        return true;
    }
}

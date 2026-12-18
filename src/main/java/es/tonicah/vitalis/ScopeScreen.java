package es.tonicah.vitalis;

import java.util.Random;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ScopeScreen extends Screen {
    private static final int W=360, H=270, X=126, Y=129;
    private static final int INK=0xff071525, TEXT=0xffd3f5ff, MINT=0xff68f5e1, GOLD=0xffffc65a;
    private final Random rng=new Random();
    private Puzzle puzzle=new Puzzle(rng);
    private Field field=new Field(rng);
    private final ItemStack sample=new ItemStack(Items.SCULK);
    private ResourceLocation atlas;
    private float scale;
    private int left,top;
    private boolean pan, moved, sliding;
    private double startX,startY,time;

    private static final Component SAMPLE_LABEL = Component.translatable("scope.vitalis.sample");
    private static final Component DONE_LABEL = Component.translatable("scope.vitalis.done");
    private static final Component ZOOM_LABEL = Component.translatable("scope.vitalis.zoom");
    private static final Component NEW_LABEL = Component.translatable("scope.vitalis.new");
    private static final Component CENTER_LABEL = Component.translatable("scope.vitalis.center");
    private static final Component HELP_LABEL = Component.translatable("scope.vitalis.help");

    private static final Component HEADER = Component.literal("VITALIS   /   ").append(Component.translatable("block.vitalis.microscope"));
    private static final Component[] ZOOM_LEVELS = {Component.literal("4×"), Component.literal("10×"), Component.literal("40×")};
    private static final Component MINUS = Component.literal("−"), PLUS = Component.literal("+"), CLOSE = Component.literal("X");
    private Component scaleLabel, countLabel, focusLabel;
    private int lastCount = -1, lastFocus = -1;

    private ScopeScreen() { super(Component.translatable("block.vitalis.microscope")); }
    static void open() { Minecraft.getInstance().setScreen(new ScopeScreen()); }
    @Override public boolean isPauseScreen() { return false; }

    private static int sizePercent=82;
    private void resizePanel(int delta) {
        sizePercent=Math.clamp(sizePercent+delta,62,97);
        scaleLabel = Component.literal(sizePercent + "%");
        pan=sliding=false;
        scale=Math.min(width/(float)W,height/(float)H)*sizePercent/100f;
        left=(int)((width-W*scale)/2);
        top=(int)((height-H*scale)/2);
    }
    @Override protected void init() {
        resizePanel(0);
        if (atlas!=null) return;
        NativeImage pixels=new NativeImage(Optics.SIZE,Optics.SIZE,false);
        for(int y=0;y<Optics.SIZE;y++) for(int x=0;x<Optics.SIZE;x++) {
            int c=Optics.pixel(x,y);
            pixels.setPixelRGBA(x,y,(c&0xff00ff00)|((c&255)<<16)|((c>>16)&255));
        }
        atlas=minecraft.getTextureManager().register("vitalis_scope",new DynamicTexture(pixels));
    }
    @Override public void removed() {
        if(atlas!=null) minecraft.getTextureManager().release(atlas);
        atlas=null;
    }

    private void panel(GuiGraphics g,int x,int y,int w,int h,int fill,int rim) {
        g.fill(x-1,y-1,x+w+1,y+h+1,0xff020912);
        g.fill(x,y,x+w,y+h,rim);
        g.fill(x+1,y+1,x+w-1,y+h-1,fill);
        g.fill(x+1,y+h-3,x+w-1,y+h-1,0x64000412);
    }
    private void label(GuiGraphics g,Component s,int x,int y,int color) {
        g.drawCenteredString(font,s,x,y,color);
    }
    private boolean inside(double x,double y,int l,int t,int w,int h) {
        return x>=l && x<l+w && y>=t && y<t+h;
    }
    private void button(GuiGraphics g,Component s,int x,int y,int w,int h,boolean active,double mx,double my) {
        boolean lit=active || inside(mx,my,x,y,w,h);
        panel(g,x,y,w,h,lit?0xff116468:0xff173550,lit?MINT:0xff497594);
        label(g,s,x+w/2,y+(h-8)/2,lit?0xffffffff:TEXT);
    }

    // Only split sprites into strips where they intersect the edge of the lens.
    private void sprite(GuiGraphics g,int x,int y,int size,int type,int blur) {
        int u=type*48,v=224+blur*48;
        int l=x-size/2,t=y-size/2;
        if(Math.hypot(Math.abs(x-X)+size/2,Math.abs(y-Y)+size/2)<93) {
            g.blit(atlas,l,t,size,size,(float)u,(float)v,48,48,512,512);
            return;
        }
        for(int j=Math.max(t,Y-92);j<Math.min(t+size,Y+93);j++) {
            int span=(int)Math.sqrt(93*93-(j-Y)*(j-Y));
            int a=Math.max(l,X-span), b=Math.min(l+size,X+span+1);
            if(a<b) g.blit(atlas,a,j,b-a,1,u+(a-l)*48f/size,v+(j-t)*48f/size,
                    Math.max(1,Math.round((b-a)*48f/size)),Math.max(1,Math.round(48f/size)),512,512);
        }
    }

    private void lens(GuiGraphics g,double mx,double my) {
        RenderSystem.enableBlend();
        g.blit(atlas,X-112,Y-112,0,0,224,224,512,512);
        for(int i=0;i<86;i++) {
            int x=(int)(84*Math.sin(i*53.1+time*.05));
            int y=(int)(84*Math.cos(i*13.4+time*.08));
            if(x*x+y*y<7400) g.fill(X+x,Y+y,X+x+1,Y+y+1,0xff288a87);
        }
        int hover=field.pick(mx-X,my-Y,time);
        int blur=Math.min(4,Math.abs(puzzle.focus-puzzle.plane));
        for(int i=0;i<Field.COUNT;i++) {
            int x=X+(int)Math.round(field.u(i,time)), y=Y+(int)Math.round(field.v(i,time));
            int size=(int)Math.round((28+2*(i%3)+Math.sin(time*2+i))*Field.ZOOM[field.zoom]);
            double radius=Math.hypot(x-X,y-Y);
            if(radius>94+size*.6) continue;
            boolean found=puzzle.found.contains(i);
            int kind=found?7:puzzle.targets.contains(i)?6:field.shape[i];
            sprite(g,x,y,size,kind,found?0:blur);
            int h=Math.max(6,size/3);
            if(hover==i && radius+h*1.42<93) {
                for(int a:new int[]{-1,1}) for(int b:new int[]{-1,1}) {
                    int px=x+a*h,py=y+b*h;
                    g.fill(px,py,px-a*4,py+1,GOLD);
                    g.fill(px,py,px+1,py-b*4,GOLD);
                }
            }
        }
        RenderSystem.disableBlend();
    }

    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial) {
        time=System.nanoTime()/1e9;
        double mx=(mouseX-left)/scale,my=(mouseY-top)/scale;
        g.fill(0,0,width,height,0xb0030711);
        g.pose().pushPose();
        g.pose().translate(left,top,0);
        g.pose().scale(scale,scale,1);
        panel(g,3,3,354,264,0xff10263c,0xff6088a6);
        panel(g,7,7,346,256,INK,0xff213e58);
        for(int x:new int[]{48,300}) panel(g,x,1,13,7,0xffb87553,0xffedb78a);
        for(int y:new int[]{53,197}) panel(g,0,y,8,12,0xffb87553,0xffedb78a);
        lens(g,mx,my);
        panel(g,69,2,209,18,0xff071728,0xff527b97);
        if (lastCount != puzzle.found.size()) {
            lastCount = puzzle.found.size();
            countLabel = Component.translatable("scope.vitalis.count", lastCount);
        }
        if (lastFocus != puzzle.focus) {
            lastFocus = puzzle.focus;
            focusLabel = Component.translatable("scope.vitalis.focus", lastFocus);
        }
        label(g,HEADER,173,7,MINT);
        button(g,MINUS,245,241,17,17,false,mx,my);
        label(g,scaleLabel,295,246,TEXT);
        button(g,PLUS,328,241,17,17,false,mx,my);
        button(g,CLOSE,334,6,16,15,false,mx,my);
        panel(g,242,26,106,52,0xff0a1c30,0xff386079);
        label(g,SAMPLE_LABEL,295,32,TEXT);
        panel(g,261,50,68,17,0xff305575,0xff98c3ce);
        g.fill(265,52,276,65,0xff7298b1);
        g.pose().pushPose();
        g.pose().translate(283,45,0);
        g.pose().scale(1.5f,1.5f,1);
        g.renderItem(sample,0,0);
        g.pose().popPose();
        panel(g,242,82,106,33,INK,0xff386079);
        label(g,puzzle.solved()?DONE_LABEL:countLabel,295,87,MINT);
        for(int i=0;i<3;i++) for(int j=-4;j<=4;j++) {
            int k=295+(i-1)*18,d=4-Math.abs(j);
            g.fill(k-d,104+j,k+d+1,105+j,i<puzzle.found.size()?GOLD:0xff355970);
        }
        label(g,ZOOM_LABEL,295,121,TEXT);
        for(int i=0;i<3;i++) button(g,ZOOM_LEVELS[i],243+i*36,133,32,19,field.zoom==i,mx,my);
        panel(g,242,158,106,44,INK,0xff386079);
        label(g,focusLabel,295,164,puzzle.sharp()?MINT:TEXT);
        g.fill(255,185,336,187,0xff3a939a);
        for(int n=0;n<=10;n++) g.fill(255+n*8,182,256+n*8,190,MINT);
        panel(g,252+puzzle.focus*8,179,7,14,0xffbe792c,GOLD);
        button(g,puzzle.solved()?NEW_LABEL:CENTER_LABEL,242,209,106,24,puzzle.solved(),mx,my);
        label(g,HELP_LABEL,126,248,TEXT);
        g.pose().popPose();
    }

    private void tickSound(float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK,pitch));
    }
    private void focus(int delta) {
        int old=puzzle.focus;
        puzzle.adjust(delta);
        if(old!=puzzle.focus) tickSound(.7f+puzzle.focus*.05f);
    }
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy) {
        focus((int)Math.signum(dy));
        return true;
    }
    @Override public boolean mouseClicked(double x,double y,int key) {
        if(key!=0) return false;
        double u=(x-left)/scale,v=(y-top)/scale;
        if(inside(u,v,245,241,17,17) || inside(u,v,328,241,17,17)) {
            resizePanel(u<295?-5:5);
            tickSound(1);
            return true;
        }
        if(inside(u,v,334,6,16,15)) { onClose(); return true; }
        if(inside(u,v,242,209,106,24)) {
            if(puzzle.solved()) { puzzle=new Puzzle(rng); field=new Field(rng); }
            else field.center();
            tickSound(1);
            return true;
        }
        for(int i=0;i<3;i++) if(inside(u,v,243+i*36,133,32,19)) {
            field.zoom=i;
            tickSound(.85f+i*.2f);
            return true;
        }
        if(inside(u,v,248,176,94,20)) {
            sliding=true;
            focus((int)Math.round((u-255)/8)-puzzle.focus);
            return true;
        }
        if(Math.hypot(u-X,v-Y)<=93) {
            pan=true; moved=false; startX=x; startY=y;
            return true;
        }
        return false;
    }
    @Override public boolean mouseDragged(double x,double y,int key,double dx,double dy) {
        if(key!=0) return false;
        if(sliding) focus((int)Math.round(((x-left)/scale-255)/8)-puzzle.focus);
        if(pan) {
            moved |= Math.hypot(x-startX,y-startY)>2*scale;
            if(moved) field.move(dx/scale,dy/scale);
        }
        return sliding || pan;
    }
    @Override public boolean mouseReleased(double x,double y,int key) {
        if(key!=0) return false;
        if(pan && !moved) {
            int i=field.pick((x-left)/scale-X,(y-top)/scale-Y,time);
            if(puzzle.mark(i)) tickSound(puzzle.solved()?1.8f:1.35f);
        }
        pan=sliding=false;
        return true;
    }
}

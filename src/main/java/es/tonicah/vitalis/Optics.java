package es.tonicah.vitalis;

// Procedural pixel art. ARGB is converted to the native texture format at upload.
final class Optics {
    static final int TILE = 48;
    static final int SIZE = 512;

    static int pixel(int x, int y) {
        if (y < 224) {
            double dx = x-112, dy = y-112;
            double r = Math.hypot(dx,dy);
            if (r > 111) return 0;
            double a = Math.atan2(dy,dx);
            if (r < 94) {
                if (r > 87 && Math.abs(Math.sin(a*4)) < .029) return 0xff6fffea;
                if (r > 90 && Math.abs(Math.sin(a*32)) < .14) return 0xff429f9f;
                int glow = (int)(23*(1-r/94) + 3*Math.sin(dx*.08+Math.sin(dy*.1)));
                return 0xff02232e + glow*257;
            }
            if (r < 96 || r > 110 || (r>101 && r<104)) return 0xff030e19;
            if (r < 97) return 0xff42838d;
            if (r>106 && r<109 && Math.cos(a*8)>.71) return 0xff47efdc;
            if (Math.abs(Math.sin(a*8))<.055) return 0xff071624;
            int shade = (int)(13-10*Math.sin(a+.6)) + (r>109 || r<98 || (r>104 && r<105) ? 44:0);
            return 0xff0a2138 + shade*0x010101;
        }
        int shape=x/TILE, blur=(y-224)/TILE;
        if (shape>7 || blur>4) return 0;
        double u=x%TILE-23.5, v=(y-224)%TILE-23.5;
        double a=Math.atan2(v,u), r=Math.hypot(u,v);
        double radius=switch(shape) {
            case 0 -> 12+2*Math.cos(a*5)+Math.sin(a*3);
            case 1 -> 12+4*Math.sin(2*a);
            case 2 -> 10+7*Math.pow(Math.cos(4*a),10);
            case 3 -> 12+3*Math.sin(a*3);
            case 4 -> 12+4*Math.cos(a*2+.6)+2*Math.cos(3*a);
            case 5 -> 11+1.6*Math.cos(12*a);
            default -> 12+3*Math.cos(2*a);
        };
        double d=r-radius;
        if (blur>0) {
            double k=Math.clamp((4+blur*1.6-d)/(10+blur*3),0,1);
            return ((int)(k*(135-23*blur))<<24)|0x38beba;
        }
        boolean gold=shape==7;
        int light=gold?0xffffe590:0xff96fff1, edge=gold?0xffffba39:0xff35e2ce;
        if (d>0) {
            if ((shape>=6 || shape==5) && d<5 && Math.abs(Math.sin(a*12))<.27) return edge;
            return d<3 ? (edge&0xffffff)|0x29000000 : 0;
        }
        if (d> -1.6) return v<0?light:edge;
        double nucleus=Math.hypot((shape>=6 ? Math.abs(u)-5 : u+1),v);
        if (nucleus<4) return nucleus<2?light:edge;
        if ((x*31+y*73)%47<2) return edge;
        return gold?0xff844718:(d> -4?0xff167c7a:0xff09505c);
    }
}

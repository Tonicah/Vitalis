package es.tonicah.vitalis;

import net.minecraft.network.chat.Component;

enum Condition {
    SWAMP("swamp", 2, 30, 0, 0, 0, Signal.FEVER, 0x9aca45),
    SCULK("sculk", 2, 0, 30, 0, 0, Signal.EAR, 0x25d7c6),
    END("end", 2, 0, 0, 30, 0, Signal.JOINT, 0xc28cf9),
    COLD("cold", 1, 5, 0, 0, 0, Signal.SNEEZE, 0x85cedf),
    FLU("flu", 2, 20, 20, 15, 0, Signal.FEVER, 0xeab458),
    BRONCHITIS("bronchitis", 2, 10, 20, 0, 0, Signal.COUGH, 0xdf9742),
    PNEUMONIA("pneumonia", 4, 35, 30, 20, 65, Signal.BREATH, 0xe35450),
    ASTHMA("asthma", 3, 25, 10, 0, 0, Signal.BREATH, 0x6abbd3),
    SINUSITIS("sinusitis", 1, 0, 10, 0, 0, Signal.SNEEZE, 0xa1d3ac),
    OTITIS("otitis", 2, 0, 10, 10, 0, Signal.EAR, 0xeaad61),
    MIGRAINE("migraine", 3, 0, 25, 15, 0, Signal.EYE, 0xcc8ae0),
    MENIERE("meniere", 3, 25, 10, 0, 0, Signal.EAR, 0x92a6ea),
    GASTROENTERITIS("gastroenteritis", 2, 10, 0, 0, 20, Signal.GUT, 0xa8ca55),
    APPENDICITIS("appendicitis", 4, 40, 20, 20, 55, Signal.PAIN, 0xe45e46),
    STONES("stones", 3, 35, 25, 10, 0, Signal.PAIN, 0xf5ce66),
    ANEMIA("anemia", 2, 15, 0, 15, 15, Signal.FATIGUE, 0xd65b64),
    HYPOTHYROIDISM("hypothyroidism", 2, 10, 15, 0, 0, Signal.CHILL, 0x86ddff),
    ARTHRITIS("arthritis", 3, 15, 30, 25, 0, Signal.JOINT, 0xe9b87a),
    GOUT("gout", 3, 35, 0, 0, 0, Signal.JOINT, 0xee805a),
    CHICKENPOX("chickenpox", 2, 10, 15, 0, 0, Signal.SKIN, 0xed847a),
    SHINGLES("shingles", 3, 15, 15, 10, 0, Signal.SKIN, 0xcc5975),
    MALARIA("malaria", 4, 30, 20, 20, 60, Signal.CHILL, 0xd5a54f),
    PLAGUE("plague", 4, 45, 30, 40, 100, Signal.SKIN, 0x9ab049);

    boolean reserved() {
        return switch (this) {
            case ANEMIA, GOUT, APPENDICITIS, STONES, HYPOTHYROIDISM, ARTHRITIS, SHINGLES, MENIERE -> true;
            default -> false;
        };
    }

    boolean primary() {
        return !reserved() && this != SINUSITIS && this != OTITIS;
    }

    static final java.util.List<Condition> CATALOG = java.util.Arrays.stream(values()).filter(Condition::primary).toList();

    enum Signal { FEVER, EAR, JOINT, SNEEZE, COUGH, BREATH, EYE, GUT, PAIN, FATIGUE, CHILL, SKIN;

        float sneezeScale(boolean cold) {
            return this == SNEEZE && cold ? .4f : 1f;
        }
    }
    enum Phase {
        EARLY, PEAK, RECOVERY;

        String key() {
            return "phase.vitalis." + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    static final int DURATION = 135 * 20;
    final String id;
    final int grade, walk, mine, attack, heal, color;
    final Signal signal;

    Condition(String id, int grade, int walk, int mine, int attack, int heal, Signal signal, int color) {
        this.id=id; this.grade=grade; this.walk=walk; this.mine=mine;
        this.attack=attack; this.heal=heal; this.signal=signal; this.color=color;
    }

    static Component display(String id) {
        return Component.translatableWithFallback("effect.vitalis." + id, id);
    }

    static Condition fromId(String id) {
        for (Condition c : values()) if (c.id.equals(id)) return c;
        return null;
    }
    static Phase phase(int remaining) {
        if (remaining <= 0 || remaining > DURATION) return null;
        if (remaining > 90 * 20) return Phase.EARLY;
        if (remaining > 30 * 20) return Phase.PEAK;
        return Phase.RECOVERY;
    }
    int factor(int ticks, int roll) {
        if (phase(ticks)==null) return 0;
        if (phase(ticks)==Phase.RECOVERY) return 1;
        if (phase(ticks)==Phase.EARLY) return 2;
        return switch(this) {
            case GOUT, ASTHMA, STONES, MENIERE, MALARIA, MIGRAINE -> ticks/200%2==0 ? 6 : 2;
            default -> 6;
        };
    }
    boolean complication(int roll) {
        return switch (this) {
            case FLU -> roll>=90;
            default -> false;
        };
    }
    boolean critical(int ticks,int roll) {
        return ticks<=900 && ticks>600 && (complication(roll) || grade==4);
    }
    boolean damagePulse(int ticks,int roll,boolean lethal) {
        return lethal && critical(ticks,roll) && ticks<=800 && ticks%40==0;
    }
    int severity(int ticks,int roll) {
        if(critical(ticks,roll)) return 5;
        int f=factor(ticks,roll);
        return f==0 ? 0 : Math.max(1,(grade*f+5)/6);
    }
}

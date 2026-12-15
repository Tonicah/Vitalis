package es.tonicah.vitalis;

enum Condition {
    SWAMP("swamp", "Fiebre del pantano", 2, 30, 0, 0, 0, Signal.FEVER, 0x9aca45),
    SCULK("sculk", "Corrupción de Sculk", 2, 0, 30, 0, 0, Signal.EAR, 0x25d7c6),
    END("end", "Cristalización del End", 2, 0, 0, 30, 0, Signal.JOINT, 0xc28cf9),
    COLD("cold", "Resfriado común", 1, 5, 0, 0, 0, Signal.SNEEZE, 0x85cedf),
    FLU("flu", "Gripe", 2, 20, 20, 15, 0, Signal.FEVER, 0xeab458),
    BRONCHITIS("bronchitis", "Bronquitis aguda", 2, 10, 20, 0, 0, Signal.COUGH, 0xdf9742),
    PNEUMONIA("pneumonia", "Neumonía", 4, 35, 30, 20, 65, Signal.BREATH, 0xe35450),
    ASTHMA("asthma", "Asma", 3, 25, 10, 0, 0, Signal.BREATH, 0x6abbd3),
    SINUSITIS("sinusitis", "Sinusitis", 1, 0, 10, 0, 0, Signal.SNEEZE, 0xa1d3ac),
    OTITIS("otitis", "Otitis media", 2, 0, 10, 10, 0, Signal.EAR, 0xeaad61),
    CONJUNCTIVITIS("conjunctivitis", "Conjuntivitis", 1, 0, 8, 5, 0, Signal.EYE, 0xfc878c),
    MIGRAINE("migraine", "Migraña", 3, 0, 25, 15, 0, Signal.EYE, 0xcc8ae0),
    MENIERE("meniere", "Enfermedad de Ménière", 3, 25, 10, 0, 0, Signal.EAR, 0x92a6ea),
    GASTROENTERITIS("gastroenteritis", "Gastroenteritis", 2, 10, 0, 0, 20, Signal.GUT, 0xa8ca55),
    APPENDICITIS("appendicitis", "Apendicitis", 4, 40, 20, 20, 55, Signal.PAIN, 0xe45e46),
    STONES("stones", "Cálculos renales", 3, 35, 25, 10, 0, Signal.PAIN, 0xf5ce66),
    ANEMIA("anemia", "Anemia ferropénica", 2, 15, 0, 15, 15, Signal.FATIGUE, 0xd65b64),
    HYPOTHYROIDISM("hypothyroidism", "Hipotiroidismo", 2, 10, 15, 0, 0, Signal.CHILL, 0x86ddff),
    ARTHRITIS("arthritis", "Artritis reumatoide", 3, 15, 30, 25, 0, Signal.JOINT, 0xe9b87a),
    GOUT("gout", "Gota", 3, 35, 0, 0, 0, Signal.JOINT, 0xee805a),
    CHICKENPOX("chickenpox", "Varicela", 2, 10, 15, 0, 0, Signal.SKIN, 0xed847a),
    SHINGLES("shingles", "Herpes zóster", 3, 15, 15, 10, 0, Signal.SKIN, 0xcc5975),
    MALARIA("malaria", "Malaria", 4, 30, 20, 20, 60, Signal.CHILL, 0xd5a54f),
    FLU1918("flu1918", "Gripe española de 1918", 4, 40, 50, 35, 80, Signal.COUGH, 0xec5650),
    PLAGUE("plague", "Peste bubónica", 4, 45, 30, 40, 100, Signal.SKIN, 0x9ab049),
    COVID("covid", "COVID-19", 4, 30, 25, 10, 30, Signal.BREATH, 0xe78163);

    enum Signal { FEVER, EAR, JOINT, SNEEZE, COUGH, BREATH, EYE, GUT, PAIN, FATIGUE, CHILL, SKIN }
    enum Phase {
        EARLY("Inicio"), PEAK("Fase aguda"), RECOVERY("Recuperación");
        final String label;
        Phase(String label) { this.label=label; }
    }

    static final int DURATION = 135 * 20;
    final String id, title;
    final int grade, walk, mine, attack, heal, color;
    final Signal signal;

    Condition(String id, String title, int grade, int walk, int mine, int attack, int heal, Signal signal, int color) {
        this.id=id; this.title=title; this.grade=grade; this.walk=walk; this.mine=mine;
        this.attack=attack; this.heal=heal; this.signal=signal; this.color=color;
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
        if (this==COVID && roll<20) return 0;
        if (phase(ticks)==null) return 0;
        if (phase(ticks)==Phase.RECOVERY) return this==COVID ? 3 : 1;
        if (phase(ticks)==Phase.EARLY) return 2;
        return switch(this) {
            case GOUT, ASTHMA, STONES, MENIERE, MALARIA, MIGRAINE -> ticks/200%2==0 ? 6 : 2;
            case COVID -> roll<65 ? 3 : 6;
            default -> 6;
        };
    }
    boolean complication(int roll) {
        return switch (this) {
            case FLU -> roll>=90;
            case FLU1918 -> roll>=50;
            case COVID -> roll>=75;
            default -> false;
        };
    }
    boolean critical(int ticks,int roll) {
        return ticks<=900 && ticks>600 && (complication(roll) || grade==4 && (this!=COVID || roll>=65));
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

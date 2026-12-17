package es.tonicah.vitalis;

import java.util.EnumSet;

record VisionProfile(int fever, int irritation, int darkness, int dizziness, int photosensitivity) {
    VisionProfile(int fever, int irritation, int darkness, int dizziness) {
        this(fever, irritation, darkness, dizziness, 0);
    }

    float glare(int light) {
        float brightness = Math.clamp(light, 0, 15) / 15f;
        return photosensitivity / 5f * brightness * brightness;
    }

    static final VisionProfile CLEAR = new VisionProfile(0, 0, 0, 0);
    private static final EnumSet<Condition> SWEAT = EnumSet.of(Condition.APPENDICITIS, Condition.BRONCHITIS,
            Condition.CHICKENPOX, Condition.FLU, Condition.GASTROENTERITIS,
            Condition.MALARIA, Condition.PLAGUE, Condition.PNEUMONIA, Condition.STONES, Condition.SWAMP);
    private static final EnumSet<Condition> DIZZY = EnumSet.of(Condition.ANEMIA, Condition.GASTROENTERITIS,
            Condition.MALARIA, Condition.MENIERE, Condition.OTITIS);
    private static final EnumSet<Condition> CLOUDY = EnumSet.of(Condition.END);

    static boolean sweats(Condition condition) {
        return SWEAT.contains(condition);
    }

    static VisionProfile forCase(Condition condition, double intensity, int grade) {
        if (grade <= 0 || intensity <= 0) return CLEAR;
        int level = Math.max(1, (int) Math.round(Math.min(1, intensity) * 4));
        int loss = switch (condition) {
            case PLAGUE, SCULK -> switch (grade) {
                case 2 -> 25;
                case 3 -> 50;
                case 4 -> 75;
                case 5 -> 90;
                default -> 0;
            };
            case ANEMIA, END, MALARIA, PNEUMONIA -> grade == 5 ? 70 : grade == 4 ? 40 : 0;
            case ASTHMA -> grade == 5 ? 70 : 0;
            default -> 0;
        };
        return new VisionProfile(sweats(condition) ? level : 0, CLOUDY.contains(condition) ? level : 0,
                loss, DIZZY.contains(condition) ? grade : 0,
                condition == Condition.MIGRAINE ? Math.min(5, grade) : 0);
    }

    VisionProfile combine(VisionProfile other) {
        return new VisionProfile(Math.max(fever, other.fever), Math.max(irritation, other.irritation),
                Math.max(darkness, other.darkness), Math.max(dizziness, other.dizziness),
                Math.max(photosensitivity, other.photosensitivity));
    }

    int packed() {
        return fever | irritation << 3 | darkness << 6 | dizziness << 13 | photosensitivity << 16;
    }

    static VisionProfile unpack(int packed) {
        return new VisionProfile(Math.min(4, packed & 7), Math.min(4, packed >> 3 & 7),
                Math.min(90, packed >> 6 & 127), Math.min(5, packed >> 13 & 7), Math.min(5, packed >> 16 & 7));
    }
}

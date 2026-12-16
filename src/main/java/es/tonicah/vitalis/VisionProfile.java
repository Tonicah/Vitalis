package es.tonicah.vitalis;

record VisionProfile(int fever, int irritation, int darkness) {
    static final VisionProfile CLEAR = new VisionProfile(0, 0, 0);

    static VisionProfile forCase(Condition condition, double intensity, boolean critical) {
        int level = (int) Math.round(Math.max(0, Math.min(1, intensity)) * 4);
        return new VisionProfile(
                condition.signal == Condition.Signal.FEVER ? level : 0,
                condition == Condition.CONJUNCTIVITIS ? level : 0,
                condition == Condition.PLAGUE && critical ? level : 0);
    }

    VisionProfile combine(VisionProfile other) {
        return new VisionProfile(Math.max(fever, other.fever), Math.max(irritation, other.irritation),
                Math.max(darkness, other.darkness));
    }

    int packed() {
        return fever | irritation << 3 | darkness << 6;
    }

    static VisionProfile unpack(int packed) {
        return new VisionProfile(Math.min(4, packed & 7), Math.min(4, packed >> 3 & 7),
                Math.min(4, packed >> 6 & 7));
    }
}

package es.tonicah.vitalis;

enum Gesture {
    NONE(0), COUGH(22), SHIVER(36), ABDOMEN(44);

    final int ticks;

    Gesture(int ticks) {
        this.ticks = ticks;
    }

    static Gesture forCue(Condition condition, Symptom cue) {
        return switch (cue) {
            case COUGH, DEEP_COUGH -> COUGH;
            case SHIVER -> SHIVER;
            case STOMACH -> condition == Condition.GASTROENTERITIS ? ABDOMEN : NONE;
            case GASP -> condition == Condition.APPENDICITIS || condition == Condition.STONES ? ABDOMEN : NONE;
            default -> NONE;
        };
    }

    float weight(float age) {
        if (age <= 0 || age >= ticks) return 0;
        float progress = Math.min(1f, Math.min(age / (ticks * .18f), (ticks - age) / (ticks * .28f)));
        return progress * progress * (3 - 2 * progress);
    }
}

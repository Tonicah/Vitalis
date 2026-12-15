package es.tonicah.vitalis;

// The atlas has three phase columns and four rows. Zero means no overlay.
final class FacePattern {
    static final int COLUMNS = 3;
    static final int ROWS = 4;
    static final int VARIANTS = 4;

    static int frame(Condition condition, int remaining) {
        var phase = Condition.phase(remaining);
        if (phase == null) return 0;
        int row = switch (condition) {
            case CHICKENPOX -> 0;
            case ANEMIA -> 1;
            case GASTROENTERITIS -> 2;
            case SCULK -> 3;
            default -> -1;
        };
        return row < 0 ? 0 : 1 + row * COLUMNS + phase.ordinal();
    }
}

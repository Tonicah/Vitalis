package es.tonicah.vitalis;

import java.util.List;

final class ClothingGeometry {
    record Box(int row, float x, float y, float z, float width, float height, float depth) {}

    static List<Box> leg(Garment garment, boolean left) {
        float offset = left ? .025F : -.025F;
        return switch (garment) {
            case THERMAL_PANTS -> pants(672, 704, offset);
            case BIO_LEGGINGS -> pants(544, 896, offset);
            case RAIN_BOOTS -> boots(736, 6, offset);
            case WADERS -> boots(800, 2, offset);
            case BIO_BOOTS -> boots(576, 6, offset);
            default -> throw new IllegalArgumentException(garment.name());
        };
    }

    private static List<Box> pants(int fabric, int knee, float offset) {
        return List.of(
                new Box(fabric, -2.38F, -.35F, -2.38F + offset, 4.76F, 12.69F + offset, 4.76F),
                new Box(fabric, -2.48F, -.5F + offset, -2.48F + offset, 4.96F, 1.25F, 4.96F),
                new Box(knee, -1.5F, 5, -2.53F, 3, 3, 1),
                new Box(fabric, -2.46F, 9 + offset, -2.46F + offset, 4.92F, 1, 4.92F));
    }

    private static List<Box> boots(int rubber, int top, float offset) {
        return List.of(
                new Box(rubber, -2.65F, top, -2.67F + offset, 5.3F, 12 - top, 5.34F),
                new Box(rubber, -2.79F, top - .15F + offset, -2.8F + offset, 5.58F, 1, 5.6F),
                new Box(rubber, -2.72F, 9.1F + offset, -3.76F + offset, 5.44F, 2.9F, 6.5F),
                new Box(768, -2.82F, 11.48F + offset, -3.9F + offset, 5.64F, 1, 6.76F));
    }

    static List<Box> sleeve(boolean slim, boolean left, int fabric, int trim, boolean shortSleeve, boolean gloves) {
        float start = left ? -1 : slim ? -2 : -3;
        float width = slim ? 3 : 4;
        float shoulder = slim ? -2.5F : -2;
        float cuff = shortSleeve ? 2.5F : 7.5F;
        var arm = new Box(fabric, start - .4F, shoulder - .4F, -2.43F,
                width + .8F, cuff - shoulder + 1, 4.86F);
        var edge = new Box(trim, start - .65F, cuff, -2.68F, width + 1.3F, 1.5F, 5.36F);
        if (!gloves) return List.of(arm, edge);
        return List.of(arm, edge, new Box(576, start - .53F, 7, -2.55F, width + 1.06F, 3.4F, 5.1F));
    }
}

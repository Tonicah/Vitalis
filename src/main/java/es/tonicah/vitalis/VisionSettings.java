package es.tonicah.vitalis;

import net.neoforged.neoforge.common.ModConfigSpec;

final class VisionSettings {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.DoubleValue INTENSITY;

    static final ModConfigSpec.DoubleValue SCALE, OPACITY, X, Y;

    static {
        var builder = new ModConfigSpec.Builder();
        INTENSITY = builder.defineInRange("firstPersonSymptomIntensity", 1.0, 0.0, 1.0);
        SCALE = builder.defineInRange("debugScale", 1.0, .5, 3.0);
        OPACITY = builder.defineInRange("debugOpacity", .72, .1, 1.0);
        X = builder.defineInRange("debugX", .01, 0.0, 1.0);
        Y = builder.defineInRange("debugY", .12, 0.0, 1.0);
        SPEC = builder.build();
    }
}

package es.tonicah.vitalis;

import net.neoforged.neoforge.common.ModConfigSpec;

final class VisionSettings {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.DoubleValue INTENSITY;

    static {
        var builder = new ModConfigSpec.Builder();
        INTENSITY = builder.defineInRange("firstPersonSymptomIntensity", 1.0, 0.0, 1.0);
        SPEC = builder.build();
    }
}

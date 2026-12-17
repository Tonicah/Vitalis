package es.tonicah.vitalis;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

final class AcquisitionConfig {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, MIGRATE, COMPLICATIONS, MOBS, PLAYERS, ENVIRONMENT, MINING, FOOD, SPONTANEOUS,
            SEASONS, FARMERS_DELIGHT, CURIOS, SIMULTANEOUS, IMMUNITY, REINFECTION;
    static final ModConfigSpec.IntValue EXPOSURE_SECONDS, SPONTANEOUS_SECONDS, MAX_CASES, WELCOME_SECONDS,
            RECOVERY_SECONDS, RESPAWN_SECONDS;
    static final ModConfigSpec.DoubleValue RADIUS, COMPLICATION_MULTIPLIER, GLOBAL, VARIATION, RESTED_MIGRAINE;
    static final List<ModConfigSpec.DoubleValue> DENSITY, ACTIVITY, DEPTH;
    static final ModConfigSpec.IntValue REST_SECONDS, MAX_FOOD, MINING_WINDOW;

    static {
        var builder = new ModConfigSpec.Builder();
        ENABLED = builder.define("enableNaturalAcquisition", false);
        MIGRATE = builder.define("migrateLegacyBalance", true);
        COMPLICATIONS = builder.define("enableComplications", true);
        COMPLICATION_MULTIPLIER = builder.defineInRange("complicationMultiplier", 1.0, 0.0, Double.MAX_VALUE);
        MOBS = builder.define("mobProximity", true);
        PLAYERS = builder.define("playerProximity", true);
        ENVIRONMENT = builder.define("environment", true);
        MINING = builder.define("mining", true);
        FOOD = builder.define("food", true);
        SPONTANEOUS = builder.define("spontaneous", true);
        SEASONS = builder.define("sereneSeasons", true);
        FARMERS_DELIGHT = builder.define("farmersDelight", true);
        CURIOS = builder.define("curios", true);
        SIMULTANEOUS = builder.define("allowSimultaneousDiseases", false);
        IMMUNITY = builder.define("naturalImmunity", true);
        REINFECTION = builder.define("allowReinfection", true);
        EXPOSURE_SECONDS = builder.defineInRange("exposureSeconds", 5, 1, 86400);
        SPONTANEOUS_SECONDS = builder.defineInRange("spontaneousSeconds", 5, 1, 86400);
        MAX_FOOD = builder.defineInRange("maxFoodCases", 1, 1, Condition.values().length);
        MINING_WINDOW = builder.defineInRange("miningWindowSeconds", 120, 1, 3600);
        MAX_CASES = builder.defineInRange("maxSimultaneousDiseases", 3, 1, Condition.values().length);
        WELCOME_SECONDS = builder.defineInRange("welcomeProtectionSeconds", 600, 0, 86400);
        RECOVERY_SECONDS = builder.defineInRange("recoveryProtectionSeconds", 300, 0, 86400);
        RESPAWN_SECONDS = builder.defineInRange("respawnDamageProtectionSeconds", 120, 0, 86400);
        REST_SECONDS = builder.defineInRange("restProtectionSeconds", 600, 0, 86400);
        RADIUS = builder.defineInRange("proximityRadius", 5.0, 0.0, 32.0);
        GLOBAL = builder.defineInRange("acquisitionMultiplier", 1.0, 0.0, 100.0);
        VARIATION = builder.defineInRange("durationVariation", .20, 0.0, 1.0);
        RESTED_MIGRAINE = builder.defineInRange("restedMigraineMultiplier", .5, 0.0, 1.0);
        DENSITY = multipliers(builder, "density", List.of("one", "twoToFive", "sixToTen", "elevenToTwenty",
                "twentyOneToThirty", "thirtyOneToFifty", "moreThanFifty"), 1, 1.25, 1.5, 2, 2.5, 3, 4);
        ACTIVITY = multipliers(builder, "miningActivity", List.of("idle", "light", "moderate", "intense"),
                .25, 1, 1.5, 2);
        DEPTH = multipliers(builder, "miningDepth", List.of("above32", "above0", "aboveMinus32",
                "aboveMinus48", "atOrBelowMinus48"), 0, .5, 1, 1.5, 2);
        SPEC = builder.build();
    }

    static int exposureSeconds() {
        return interval(EXPOSURE_SECONDS.get(), 60);
    }

    static int spontaneousSeconds() {
        return interval(SPONTANEOUS_SECONDS.get(), 300);
    }

    private static int interval(int configured, int previous) {
        return configured == previous && MIGRATE.get() ? 5 : configured;
    }

    private static List<ModConfigSpec.DoubleValue> multipliers(ModConfigSpec.Builder builder, String group,
                                                                List<String> names, double... defaults) {
        builder.push(group);
        var values = new java.util.ArrayList<ModConfigSpec.DoubleValue>();
        for (int i = 0; i < defaults.length; i++) {
            values.add(builder.defineInRange(names.get(i), defaults[i], 0, 100));
        }
        builder.pop();
        return List.copyOf(values);
    }
}

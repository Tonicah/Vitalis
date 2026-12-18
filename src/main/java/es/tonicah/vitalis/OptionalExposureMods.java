package es.tonicah.vitalis;

import static es.tonicah.vitalis.DebugText.label;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.fml.ModList;

final class OptionalExposureMods {
    private static final TagKey<Biome> SEASON_BLACKLIST = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("sereneseasons", "blacklisted_biomes"));

    private record SeasonSample(long minute, int season, boolean applicable) {}
    private final Map<ResourceKey<Level>, SeasonSample> seasons = new HashMap<>();
    private Method getSeasonState;
    private Method getSeason;
    private Method allowsDimension;
    private Field seasonConfig;
    final boolean sereneSeasons = ModList.get().isLoaded("sereneseasons");
    final boolean farmersDelight = ModList.get().isLoaded("farmersdelight");

    OptionalExposureMods() {
        if (sereneSeasons) {
            try {
                getSeasonState = Class.forName("sereneseasons.api.season.SeasonHelper")
                        .getMethod("getSeasonState", Level.class);
                getSeason = Class.forName("sereneseasons.api.season.ISeasonState").getMethod("getSeason");
                seasonConfig = Class.forName("sereneseasons.init.ModConfig").getField("seasons");
                allowsDimension = seasonConfig.getType().getMethod("isDimensionWhitelisted", ResourceKey.class);
            } catch (ReflectiveOperationException | LinkageError error) {
                disableSeasons(error);
            }
        }
    }

    int season(ServerLevel level, Holder<Biome> biome) {
        if (getSeasonState == null || !AcquisitionConfig.SEASONS.get() || biome.is(SEASON_BLACKLIST)) return -1;
        long minute = level.getGameTime() / 1200;
        var sample = seasons.get(level.dimension());
        if (sample != null && sample.minute == minute) return sample.season;
        int season = -1;
        boolean applicable = false;
        try {
            if (Boolean.TRUE.equals(allowsDimension.invoke(seasonConfig.get(null), level.dimension()))) {
                applicable = true;
                Object state = getSeasonState.invoke(null, level);
                if (state != null) {
                    season = switch (((Enum<?>) getSeason.invoke(state)).name()) {
                        case "SPRING" -> 0;
                        case "SUMMER" -> 1;
                        case "AUTUMN" -> 2;
                        case "WINTER" -> 3;
                        default -> -1;
                    };
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            disableSeasons(error);
        }
        seasons.put(level.dimension(), new SeasonSample(minute, season, applicable));
        return season;
    }

    String seasonStatus(ServerLevel level, Holder<Biome> biome) {
        int effective = season(level, biome);
        var sample = seasons.get(level.dimension());
        boolean excluded = biome.is(SEASON_BLACKLIST) || sample != null && !sample.applicable();
        return DebugText.integration(sereneSeasons, AcquisitionConfig.SEASONS.get(),
                getSeasonState != null && (effective >= 0 || excluded),
                excluded ? label("excluded") : Exposure.seasonName(effective));
    }

    private void disableSeasons(Throwable error) {
        getSeasonState = null;
        LogUtils.getLogger().warn("Vitalis: Serene Seasons no disponible para adquisición.", error);
    }
}

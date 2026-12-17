package net.neoforged.fml.config;

import com.electronwill.nightconfig.core.CommentedConfig;

public final class VitalisTestConfig {
    public static void load(IConfigSpec spec, String key, Object value) {
        var config = CommentedConfig.inMemory();
        spec.correct(config);
        config.set(key, value);
        spec.acceptConfig(new LoadedConfig(config, null, null));
    }
}

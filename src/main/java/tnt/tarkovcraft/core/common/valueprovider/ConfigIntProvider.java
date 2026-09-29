package tnt.tarkovcraft.core.common.valueprovider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.toma.configuration.config.validate.NumberRange;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviderType;
import tnt.tarkovcraft.core.common.init.CoreNumberProviders;

public final class ConfigIntProvider extends IntProvider implements ConfigValueProvider {

    public static final MapCodec<ConfigIntProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> ConfigValueProvider.baseCodec(instance).and(
            Codec.INT.optionalFieldOf("default", 0).forGetter(t -> t.fallbackValue)
    ).apply(instance, ConfigIntProvider::new));

    private final String configId;
    private final String configPath;
    private final int fallbackValue;

    public ConfigIntProvider(String configId, String configPath, int fallbackValue) {
        this.configId = configId;
        this.configPath = configPath;
        this.fallbackValue = fallbackValue;
    }

    @Override
    public int sample(RandomSource random) {
        return this.getConfigValue().intValue();
    }

    @Override
    public int getMinValue() {
        return this.resolveRangeValue(NumberRange::min, this::getFallbackValueAsInt);
    }

    @Override
    public int getMaxValue() {
        return this.resolveRangeValue(NumberRange::max, this::getFallbackValueAsInt);
    }

    @Override
    public String getConfigId() {
        return configId;
    }

    @Override
    public String getConfigPath() {
        return configPath;
    }

    @Override
    public double getFallbackValue() {
        return fallbackValue;
    }

    @Override
    public IntProviderType<?> getType() {
        return CoreNumberProviders.CONFIG_INT.get();
    }
}

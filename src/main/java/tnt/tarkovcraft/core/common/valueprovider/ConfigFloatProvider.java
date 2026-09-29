package tnt.tarkovcraft.core.common.valueprovider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.toma.configuration.config.validate.NumberRange;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviderType;
import tnt.tarkovcraft.core.common.init.CoreNumberProviders;

public final class ConfigFloatProvider extends FloatProvider implements ConfigValueProvider {

    public static final MapCodec<ConfigFloatProvider> CODEC = RecordCodecBuilder.mapCodec(instance -> ConfigValueProvider.baseCodec(instance).and(
            Codec.FLOAT.optionalFieldOf("default", 0.0F).forGetter(t -> t.fallbackValue)
    ).apply(instance, ConfigFloatProvider::new));

    private final String configId;
    private final String configPath;
    private final float fallbackValue;

    public ConfigFloatProvider(String configId, String path, float fallbackValue) {
        this.configId = configId;
        this.configPath = path;
        this.fallbackValue = fallbackValue;
    }

    @Override
    public float sample(RandomSource random) {
        return this.getConfigValue().floatValue();
    }

    @Override
    public float getMinValue() {
        return this.resolveRangeValue(NumberRange::min, this::getFallbackValueAsFloat);
    }

    @Override
    public float getMaxValue() {
        return this.resolveRangeValue(NumberRange::max, this::getFallbackValueAsFloat);
    }

    @Override
    public String getConfigId() {
        return this.configId;
    }

    @Override
    public String getConfigPath() {
        return this.configPath;
    }

    @Override
    public double getFallbackValue() {
        return this.fallbackValue;
    }

    @Override
    public FloatProviderType<?> getType() {
        return CoreNumberProviders.CONFIG_FLOAT.get();
    }
}

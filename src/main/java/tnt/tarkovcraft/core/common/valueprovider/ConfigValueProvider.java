package tnt.tarkovcraft.core.common.valueprovider;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.toma.configuration.Configuration;
import dev.toma.configuration.config.validate.NumberRange;
import dev.toma.configuration.config.value.IConfigValue;
import dev.toma.configuration.config.value.IConfigValueReadable;
import dev.toma.configuration.config.value.INumericValue;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public interface ConfigValueProvider {

    String getConfigId();

    String getConfigPath();

    double getFallbackValue();

    default float getFallbackValueAsFloat() {
        return (float) this.getFallbackValue();
    }

    default int getFallbackValueAsInt() {
        return (int) this.getFallbackValue();
    }

    @SuppressWarnings("unchecked")
    default <N extends Number & Comparable<N>> N resolveRangeValue(Function<NumberRange<N>, N> resolver, Supplier<N> defaultValue) {
        var valueHolder = this.getConfigValueHolder();
        return valueHolder.map(value -> {
            if (value instanceof INumericValue<?> numericValue) {
                NumberRange<N> range = (NumberRange<N>) numericValue.getRange();
                return resolver.apply(range);
            }
            return defaultValue.get();
        }).orElseGet(defaultValue);
    }

    default Optional<IConfigValue<Number>> getConfigValueHolder() {
        return Configuration.getConfig(this.getConfigId())
                .flatMap(holder -> holder.getConfigValue(this.getConfigPath(), Number.class));
    }

    default Number getConfigValue() {
        return this.getConfigValueHolder()
                .map(holder -> holder.get(IConfigValueReadable.Mode.SAVED))
                .orElse(this.getFallbackValue());
    }

    static <T extends ConfigValueProvider> Products.P2<RecordCodecBuilder.Mu<T>, String, String> baseCodec(RecordCodecBuilder.Instance<T> instance) {
        return instance.group(
                Codec.STRING.fieldOf("config_id").forGetter(ConfigValueProvider::getConfigId),
                Codec.STRING.fieldOf("path").forGetter(ConfigValueProvider::getConfigPath)
        );
    }
}

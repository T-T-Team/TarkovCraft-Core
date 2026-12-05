package tnt.tarkovcraft.core.common.valueprovider;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviderType;
import tnt.tarkovcraft.core.common.data.duration.Duration;
import tnt.tarkovcraft.core.common.init.CoreNumberProviders;

public final class DurationIntProvider extends IntProvider {

    public static final MapCodec<DurationIntProvider> CODEC = Duration.STRING_CODEC
            .xmap(DurationIntProvider::new, t -> t.duration).fieldOf("value");

    private final Duration duration;

    public DurationIntProvider(Duration duration) {
        this.duration = duration;
    }

    @Override
    public int sample(RandomSource random) {
        return this.duration.tickValue();
    }

    @Override
    public int getMinValue() {
        return this.duration.tickValue();
    }

    @Override
    public int getMaxValue() {
        return this.duration.tickValue();
    }

    @Override
    public IntProviderType<?> getType() {
        return CoreNumberProviders.DURATION.get();
    }
}

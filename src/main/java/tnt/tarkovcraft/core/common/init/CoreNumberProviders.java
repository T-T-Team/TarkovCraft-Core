package tnt.tarkovcraft.core.common.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviderType;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviderType;
import net.neoforged.neoforge.registries.DeferredRegister;
import tnt.tarkovcraft.core.TarkovCraftCore;
import tnt.tarkovcraft.core.common.valueprovider.ConfigFloatProvider;
import tnt.tarkovcraft.core.common.valueprovider.ConfigIntProvider;
import tnt.tarkovcraft.core.common.valueprovider.DurationIntProvider;

import java.util.function.Supplier;

public final class CoreNumberProviders {

    public static final DeferredRegister<IntProviderType<?>> INT_REGISTRY = DeferredRegister.create(Registries.INT_PROVIDER_TYPE, TarkovCraftCore.MOD_ID);
    public static final DeferredRegister<FloatProviderType<?>> FLOAT_REGISTRY = DeferredRegister.create(Registries.FLOAT_PROVIDER_TYPE, TarkovCraftCore.MOD_ID);

    // Ints
    public static final Supplier<IntProviderType<ConfigIntProvider>> CONFIG_INT = registerInt("config", ConfigIntProvider.CODEC);
    public static final Supplier<IntProviderType<DurationIntProvider>> DURATION = registerInt("duration", DurationIntProvider.CODEC);

    // Floats
    public static final Supplier<FloatProviderType<ConfigFloatProvider>> CONFIG_FLOAT = registerFloat("config", ConfigFloatProvider.CODEC);

    private static <T extends IntProvider> Supplier<IntProviderType<T>> registerInt(String name, MapCodec<T> codec) {
        return INT_REGISTRY.register(name, () -> () -> codec);
    }

    private static <T extends FloatProvider> Supplier<FloatProviderType<T>> registerFloat(String name, MapCodec<T> codec) {
        return FLOAT_REGISTRY.register(name, () -> () -> codec);
    }
}

package cn.neoforged.neoforge.common.extensions;

import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import cn.neoforged.neoforge.registries.holdersets.AnyHolderSet;

/**
 * NeoForge 兼容层：HolderGetter.Provider 扩展。
 */
public interface HolderGetterProviderExtension extends HolderGetter.Provider {
    /**
     * {@return 注册表中全部元素的 HolderSet，或不可用时为空}
     */
    @SuppressWarnings("unchecked")
    default <T> Optional<AnyHolderSet<T>> getCompleteHolderSet(ResourceKey<? extends Registry<T>> registry) {
        HolderLookup.RegistryLookup<T> lookup = (HolderLookup.RegistryLookup<T>) self().lookup(registry).orElse(null);
        return lookup == null ? Optional.empty() : Optional.of(new AnyHolderSet<>(lookup));
    }

    /**
     * {@return 注册表中全部元素的 HolderSet，不可用时抛出}
     */
    default <T> AnyHolderSet<T> getCompleteHolderSetOrThrow(ResourceKey<? extends Registry<T>> registry) {
        return getCompleteHolderSet(registry).orElseThrow(
            () -> new IllegalStateException("The complete HolderSet (AnyHolderSet) is missing for registry " + registry.identifier()));
    }

    private HolderGetter.Provider self() {
        return (HolderGetter.Provider) this;
    }
}

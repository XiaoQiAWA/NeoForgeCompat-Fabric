package cn.neoforged.neoforge.common.extensions;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;

public interface ILevelReaderExtension {
    private LevelReader self() {
        return (LevelReader) this;
    }

    default boolean isAreaLoaded(BlockPos center, int range) {
        return self().hasChunksAt(center.offset(-range, -range, -range), center.offset(range, range, range));
    }

    /**
     * 从 ResourceKey 获取 Holder 的快捷方法。
     * 见 {@link IHolderLookupProviderExtension}
     *
     * @throws IllegalStateException 若注册表或键不存在。
     */
    default <T> Holder<T> holderOrThrow(ResourceKey<T> key) {
        return self().registryAccess().lookupOrThrow(key.registryKey()).getOrThrow(key);
    }

    /**
     * 从 ResourceKey 获取可选 Holder 的快捷方法。
     * 见 {@link IHolderLookupProviderExtension}
     */
    default <T> Optional<Holder.Reference<T>> holder(ResourceKey<T> key) {
        return self().registryAccess().lookupOrThrow(key.registryKey()).get(key);
    }
}

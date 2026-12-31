package cn.neoforged.neoforge.common.data;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.stream.Stream;

/**
 * NeoForge 兼容层：带条件的战利品子表上下文。
 *
 * <p>NeoForge 允许在数据生成时按条件过滤战利品子表；
 * 原版 26.4 无此机制，兼容层委托给原始上下文。</p>
 */
public record ConditionalLootTableSubProviderContext(
    LootTableSubProvider.Context delegate,
    List<?> conditions) implements LootTableSubProvider.Context {

  @Override
  public Holder.Reference<LootTable> accept(ResourceKey<LootTable> key, LootTable.Builder value) {
    return delegate.accept(key, value);
  }

  @Override
  public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
    return delegate.lookup(key);
  }

  @Override
  public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
    return delegate.listContextElements(key);
  }
}

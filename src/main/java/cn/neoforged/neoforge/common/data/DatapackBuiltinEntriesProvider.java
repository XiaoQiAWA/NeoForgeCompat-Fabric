package cn.neoforged.neoforge.common.data;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

/**
 * NeoForge 兼容层：数据包内置条目提供者桩。
 *
 * <p>Fabric 上内置注册表条目由加载器统一管理，此类仅保留 API 形状。</p>
 */
public class DatapackBuiltinEntriesProvider implements DataProvider {
  private final PackOutput output;
  private final CompletableFuture<HolderLookup.Provider> registries;

  public DatapackBuiltinEntriesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
    this.output = output;
    this.registries = registries;
  }

  @Override
  public CompletableFuture<?> run(CachedOutput cache) {
    return CompletableFuture.completedFuture(null);
  }

  @Override
  public String getName() {
    return "neoforge_compat_datapack_builtins";
  }
}

package cn.neoforged.neoforge.registries;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;

import java.util.concurrent.CompletableFuture;

/**
 * NeoForge 兼容层：数据包注册表钩子。
 *
 * <p>Fabric 上数据包注册表由原版装载流程处理，此类仅保留 API 形状与注册表分类查询。</p>
 */
public final class DataPackRegistriesHooks {
  /** 该包类型是否为数据包注册表包。 */
  public static boolean isRegistryPack(PackType type) {
    return true;
  }

  /** 该注册表是否可在数据包中重载（原版 26.4 无此分类，统一返回 false）。 */
  public static boolean isReloadableRegistry(ResourceKey<? extends Registry<?>> registry) {
    return false;
  }

  /** 该注册表是否为"世界"注册表（存档级，统一返回 false）。 */
  public static boolean isWorldRegistry(ResourceKey<? extends Registry<?>> registry) {
    return false;
  }

  /** 该注册表是否同步到客户端（统一返回 false）。 */
  public static boolean isSyncedRegistry(ResourceKey<? extends Registry<?>> registry) {
    return false;
  }

  /** 获取注册表装载上下文。 */
  public static CompletableFuture<HolderLookup.Provider> loaderData() {
    return CompletableFuture.completedFuture(HolderLookup.Provider.create(java.util.stream.Stream.empty()));
  }

  private DataPackRegistriesHooks() {
  }
}

package cn.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * NeoForge 兼容层：注册表装载管理器桩。
 *
 * <p>Fabric 上注册表由加载器统一管理，此处仅保留查询入口。</p>
 */
public final class RegistryManager {
  /** 按注册表键查询注册表（未装载时返回 null）。 */
  public static <T> Registry<T> getRegistry(ResourceKey<Registry<T>> key) {
    return null;
  }

  private RegistryManager() {
  }
}
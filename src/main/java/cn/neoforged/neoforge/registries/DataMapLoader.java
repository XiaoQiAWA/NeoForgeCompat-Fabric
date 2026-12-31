package cn.neoforged.neoforge.registries;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;

import java.util.Map;

/**
 * NeoForge 兼容层：DataMap 装载钩子。
 *
 * <p>Fabric 上 data map 直接由原版装载流程处理，此处仅保留 API 形状。</p>
 */
public final class DataMapLoader {
  /** 装载单个 data map。 */
  public static void loadDataMap(Identifier registryId, Identifier dataMapId, Object loader) {
  }

  /** 已知的 data map 文件。 */
  public static Map<Identifier, ?> getDataMaps(HolderLookup.Provider provider) {
    return Map.of();
  }

  private DataMapLoader() {
  }
}
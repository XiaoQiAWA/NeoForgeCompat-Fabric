package cn.neoforged.fml.config;

import cn.neoforged.fml.ModContainer;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** NeoForge 兼容层：配置管理桩（Fabric 上配置不跨端同步）。 */
public final class ModConfigs {
  private static final List<ModConfig> LOADED = Collections.synchronizedList(new java.util.ArrayList<>());

  public static void registerConfig(ModConfig config) {
    LOADED.add(config);
  }

  public static List<ModConfig> getConfigs() {
    return List.copyOf(LOADED);
  }

  public static Optional<ModConfig> get(ModConfig.Type type, String fileName) {
    return LOADED.stream().filter(c -> c.getType() == type && c.getFullPath() != null && c.getFullPath().getFileName().toString().equals(fileName)).findFirst();
  }

  public static void unload(List<ModContainer> containers) {
    LOADED.clear();
  }

  private ModConfigs() {
  }
}
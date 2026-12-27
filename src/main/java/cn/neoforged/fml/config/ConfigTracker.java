package cn.neoforged.fml.config;

import cn.neoforged.fml.ModContainer;
import cn.neoforged.fml.event.config.ModConfigEvent;
import cn.neoforged.neoforge.common.ModConfigSpec;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**  NeoForge 兼容层：模组配置追踪器。 */
public final class ConfigTracker {
  public static final ConfigTracker INSTANCE = new ConfigTracker();

  private final List<ModConfig> configs = new CopyOnWriteArrayList<>();

  private ConfigTracker() {
  }

  public ModConfig registerConfig(ModConfig.Type type, ModConfigSpec spec, ModContainer container, String fileName) {
    Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);
    ModConfig config = new ModConfig(type, container.getModId(), spec, path);
    configs.add(config);
    loadConfig(config, path, ModConfigEvent.Loading::new);
    return config;
  }

  /**  从磁盘重新读取配置并在模组总线上广播事件。 */
  public static ModConfig loadConfig(ModConfig config, Path path, Function<ModConfig, ModConfigEvent> eventFactory) {
    config.getSpec().load(path);
    config.setFullPath(path);
    NeoForgeRegistrationBridge.getOrCreateModBus().post(eventFactory.apply(config));
    return config;
  }

  public ModConfig getConfig(String modId, ModConfig.Type type) {
    for (ModConfig config : configs) {
      if (config.getModId().equals(modId) && config.getType() == type) {
        return config;
      }
    }
    return null;
  }

  public List<ModConfig> getModConfigs() {
    return configs;
  }
}

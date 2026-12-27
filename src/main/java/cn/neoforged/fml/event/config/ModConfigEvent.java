package cn.neoforged.fml.event.config;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.config.ModConfig;
import cn.neoforged.fml.event.IModBusEvent;

/**  NeoForge 兼容层：模组配置加载/重载事件。 */
public abstract class ModConfigEvent extends Event implements IModBusEvent {
  private final ModConfig config;

  protected ModConfigEvent(ModConfig config) {
    this.config = config;
  }

  public ModConfig getConfig() {
    return config;
  }

  public static class Loading extends ModConfigEvent {
    public Loading(ModConfig config) {
      super(config);
    }
  }

  public static class Reloading extends ModConfigEvent {
    public Reloading(ModConfig config) {
      super(config);
    }
  }
}

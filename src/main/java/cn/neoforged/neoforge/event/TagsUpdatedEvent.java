package cn.neoforged.neoforge.event;

import net.minecraft.core.RegistryAccess;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：标签更新事件。 */
public class TagsUpdatedEvent extends Event {
  private final RegistryAccess registries;
  private final UpdateCause updateCause;

  public TagsUpdatedEvent(RegistryAccess registries) {
    this(registries, UpdateCause.SERVER_DATA_RELOAD);
  }

  public TagsUpdatedEvent(RegistryAccess registries, UpdateCause updateCause) {
    this.registries = registries;
    this.updateCause = updateCause;
  }

  public RegistryAccess getRegistries() {
    return registries;
  }

  /**  NeoForge 26.4 名称，与 getRegistries() 等价。 */
  public RegistryAccess getRegistryAccess() {
    return registries;
  }

  public UpdateCause getUpdateCause() {
    return updateCause;
  }

  public boolean shouldUpdateStaticData() {
    return true;
  }

  public enum UpdateCause {
    CLIENT_PACKET_RECEIVED,
    SERVER_DATA_RELOAD
  }
}

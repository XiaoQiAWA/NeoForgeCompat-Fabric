package cn.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import cn.neoforged.bus.api.Event;

/** NeoForge 兼容层：实体事件基类。 */
public abstract class EntityEvent extends Event {
  private final Entity entity;

  protected EntityEvent(Entity entity) {
    this.entity = entity;
  }

  public Entity getEntity() {
    return entity;
  }

  /** 实体构造时触发。 */
  public static class EntityConstructing extends EntityEvent {
    public EntityConstructing(Entity entity) {
      super(entity);
    }
  }
}

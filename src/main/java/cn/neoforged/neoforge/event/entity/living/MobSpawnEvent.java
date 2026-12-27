package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import cn.neoforged.neoforge.event.entity.EntityEvent;

/** NeoForge 兼容层：生物生成事件基类。 */
public abstract class MobSpawnEvent extends EntityEvent {
  private final ServerLevelAccessor level;
  private final double x;
  private final double y;
  private final double z;

  protected MobSpawnEvent(Mob mob, ServerLevelAccessor level, double x, double y, double z) {
    super(mob);
    this.level = level;
    this.x = x;
    this.y = y;
    this.z = z;
  }

  @Override
  public Mob getEntity() {
    return (Mob) super.getEntity();
  }

  public ServerLevelAccessor getLevel() {
    return this.level;
  }

  public double getX() {
    return this.x;
  }

  public double getY() {
    return this.y;
  }

  public double getZ() {
    return this.z;
  }
}

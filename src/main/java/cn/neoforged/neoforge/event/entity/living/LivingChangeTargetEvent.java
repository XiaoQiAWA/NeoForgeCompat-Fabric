package cn.neoforged.neoforge.event.entity.living;

import cn.neoforged.bus.api.ICancellableEvent;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：生物即将切换攻击目标时触发。
 *
 * <p>事件可取消（保持原目标不变），也可通过 {@link #setNewAboutToBeSetTarget} 改写新目标。</p>
 */
public class LivingChangeTargetEvent extends LivingEvent implements ICancellableEvent {
  private final ILivingTargetType targetType;
  @Nullable
  private final LivingEntity originalAboutToBeSetTarget;
  @Nullable
  private LivingEntity newAboutToBeSetTarget;

  public LivingChangeTargetEvent(LivingEntity entity, @Nullable LivingEntity aboutToBeSetTarget, ILivingTargetType targetType) {
    super(entity);
    this.originalAboutToBeSetTarget = aboutToBeSetTarget;
    this.newAboutToBeSetTarget = aboutToBeSetTarget;
    this.targetType = targetType;
  }

  @Nullable
  public LivingEntity getNewAboutToBeSetTarget() {
    return this.newAboutToBeSetTarget;
  }

  public void setNewAboutToBeSetTarget(@Nullable LivingEntity newAboutToBeSetTarget) {
    this.newAboutToBeSetTarget = newAboutToBeSetTarget;
  }

  public ILivingTargetType getTargetType() {
    return this.targetType;
  }

  @Nullable
  public LivingEntity getOriginalAboutToBeSetTarget() {
    return this.originalAboutToBeSetTarget;
  }

  public interface ILivingTargetType {
  }

  public enum LivingTargetType implements ILivingTargetType {
    MOB_TARGET,
    BEHAVIOR_TARGET
  }
}

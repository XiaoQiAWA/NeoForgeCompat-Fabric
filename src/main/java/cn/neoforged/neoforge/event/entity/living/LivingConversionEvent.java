package cn.neoforged.neoforge.event.entity.living;

import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：生物转换事件。 */
public abstract class LivingConversionEvent extends LivingEvent {
  public LivingConversionEvent(LivingEntity entity) {
    super(entity);
  }

  public static class Pre extends LivingConversionEvent implements ICancellableEvent {
    private final EntityType<? extends LivingEntity> outcome;
    private final Consumer<Integer> timer;

    public Pre(LivingEntity entity, EntityType<? extends LivingEntity> outcome, Consumer<Integer> timer) {
      super(entity);
      this.outcome = outcome;
      this.timer = timer;
    }

    public EntityType<? extends LivingEntity> getOutcome() {
      return outcome;
    }

    public void setConversionTimer(int timer) {
      this.timer.accept(timer);
    }
  }

  public static class Post extends LivingConversionEvent {
    private final LivingEntity outcome;

    public Post(LivingEntity entity, LivingEntity outcome) {
      super(entity);
      this.outcome = outcome;
    }

    public LivingEntity getOutcome() {
      return outcome;
    }
  }
}

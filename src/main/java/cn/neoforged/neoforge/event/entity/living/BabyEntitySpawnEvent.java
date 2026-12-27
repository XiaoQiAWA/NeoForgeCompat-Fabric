package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.bus.api.ICancellableEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：繁殖生成幼崽事件。 */
public class BabyEntitySpawnEvent extends cn.neoforged.bus.api.Event implements ICancellableEvent {
  private final Mob parentA;
  private final Mob parentB;
  @Nullable
  private final Player causedByPlayer;
  @Nullable
  private AgeableMob child;

  public BabyEntitySpawnEvent(Mob parentA, Mob parentB, @Nullable AgeableMob proposedChild) {
    Player causedByPlayer = null;
    if (parentA instanceof Animal animal) {
      causedByPlayer = animal.getLoveCause();
    }
    if (causedByPlayer == null && parentB instanceof Animal animal) {
      causedByPlayer = animal.getLoveCause();
    }
    this.parentA = parentA;
    this.parentB = parentB;
    this.causedByPlayer = causedByPlayer;
    this.child = proposedChild;
  }

  public Mob getParentA() {
    return parentA;
  }

  public Mob getParentB() {
    return parentB;
  }

  @Nullable
  public Player getCausedByPlayer() {
    return causedByPlayer;
  }

  @Nullable
  public AgeableMob getChild() {
    return child;
  }

  public void setChild(@Nullable AgeableMob proposedChild) {
    this.child = proposedChild;
  }
}

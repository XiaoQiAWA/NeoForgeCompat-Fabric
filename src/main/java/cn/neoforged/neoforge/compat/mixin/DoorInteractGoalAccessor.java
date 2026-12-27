package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.DoorInteractGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**  通过访问器读取 {@link DoorInteractGoal} 的受保护 {@code mob} 字段。 */
@Mixin(DoorInteractGoal.class)
public interface DoorInteractGoalAccessor {
  @Accessor("mob")
  Mob neocompat$getMob();
}

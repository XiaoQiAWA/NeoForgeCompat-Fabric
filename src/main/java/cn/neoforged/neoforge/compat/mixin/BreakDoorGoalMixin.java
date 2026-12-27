package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.BreakDoorGoal;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  僵尸破门时的破坏行为判定。 */
@Mixin(BreakDoorGoal.class)
public abstract class BreakDoorGoalMixin {
  @WrapOperation(
      method = "canUse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
    Mob mob = ((DoorInteractGoalAccessor) (Object) this).neocompat$getMob();
    if (rule == GameRules.MOB_GRIEFING && mob != null && mob.level() instanceof ServerLevel serverLevel) {
      return EventHooks.canEntityGrief(serverLevel, mob);
    }
    return original.call(rules, rule);
  }
}

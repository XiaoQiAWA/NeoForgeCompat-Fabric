package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**  兔子拔萝卜/破坏作物时的破坏行为判定。 */
@Mixin(RemoveBlockGoal.class)
public abstract class RemoveBlockGoalMixin {
  @Shadow
  @Final
  private Mob removerMob;

  @WrapOperation(
      method = "canUse",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
    if (rule == GameRules.MOB_GRIEFING && this.removerMob.level() instanceof ServerLevel serverLevel) {
      return EventHooks.canEntityGrief(serverLevel, this.removerMob);
    }
    return original.call(rules, rule);
  }
}

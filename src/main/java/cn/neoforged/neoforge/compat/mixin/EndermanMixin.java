package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**  末影人放置/拾取方块的破坏行为判定。 */
public final class EndermanMixin {
  private EndermanMixin() {
  }

  @Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanLeaveBlockGoal")
  public abstract static class LeaveBlockGoalMixin {
    @Shadow
    @Final
    Enderman enderman;

    @WrapOperation(
        method = "canUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object neocompat$leaveGriefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
      if (rule == GameRules.MOB_GRIEFING && this.enderman.level() instanceof ServerLevel serverLevel) {
        return EventHooks.canEntityGrief(serverLevel, this.enderman);
      }
      return original.call(rules, rule);
    }
  }

  @Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanTakeBlockGoal")
  public abstract static class TakeBlockGoalMixin {
    @Shadow
    @Final
    Enderman enderman;

    @WrapOperation(
        method = "canUse",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object neocompat$takeGriefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
      if (rule == GameRules.MOB_GRIEFING && this.enderman.level() instanceof ServerLevel serverLevel) {
        return EventHooks.canEntityGrief(serverLevel, this.enderman);
      }
      return original.call(rules, rule);
    }
  }
}

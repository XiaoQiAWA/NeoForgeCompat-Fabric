package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  小火球点火时的破坏行为判定。 */
@Mixin(SmallFireball.class)
public abstract class SmallFireballMixin {
  @WrapOperation(
      method = "onHitBlock",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                    @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) net.minecraft.server.level.ServerLevel serverLevel,
                                    @com.llamalad7.mixinextras.sugar.Local net.minecraft.world.entity.Entity owner) {
    if (rule == GameRules.MOB_GRIEFING) {
      return EventHooks.canEntityGrief(serverLevel, owner);
    }
    return original.call(rules, rule);
  }
}

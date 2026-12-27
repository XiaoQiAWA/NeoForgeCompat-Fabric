package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  小火球点火时的破坏行为判定。 */
@Mixin(SmallFireball.class)
public abstract class SmallFireballMixin {
  @WrapOperation(
      method = "onHitBlock",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
    if (rule == GameRules.MOB_GRIEFING) {
      SmallFireball self = (SmallFireball) (Object) this;
      if (self.level() instanceof ServerLevel serverLevel) {
        // (Freecode) 短路进入此处时 owner 已确定为 Mob，直接返回事件判定结果
        return EventHooks.canEntityGrief(serverLevel, self.getOwner());
      }
    }
    return original.call(rules, rule);
  }
}

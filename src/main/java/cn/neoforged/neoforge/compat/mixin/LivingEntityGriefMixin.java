package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  凋灵击杀生物生成凋零玫瑰时的破坏行为判定。 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityGriefMixin {
  @WrapOperation(
      method = "createWitherRose",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                    @Local(argsOnly = true) @Nullable LivingEntity killer) {
    if (rule == GameRules.MOB_GRIEFING) {
      LivingEntity self = (LivingEntity) (Object) this;
      if (self.level() instanceof ServerLevel serverLevel) {
        return EventHooks.canEntityGrief(serverLevel, killer);
      }
    }
    return original.call(rules, rule);
  }
}

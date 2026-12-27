package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  生物踩踏耕地时的破坏行为判定。 */
@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {
  @WrapOperation(
      method = "fallOn",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                    @Local(argsOnly = true) Level level, @Local(argsOnly = true) Entity entity) {
    if (rule == GameRules.MOB_GRIEFING && level instanceof ServerLevel serverLevel) {
      return EventHooks.canEntityGrief(serverLevel, entity);
    }
    return original.call(rules, rule);
  }
}

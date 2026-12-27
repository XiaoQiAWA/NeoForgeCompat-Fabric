package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**  爆炸时的破坏行为判定。 */
@Mixin(ServerExplosion.class)
public abstract class ServerExplosionMixin {
  @Shadow
  @Final
  private ServerLevel level;

  @Shadow
  private @org.jspecify.annotations.Nullable Entity source;

  @WrapOperation(
      method = {"canTriggerBlocks", "shouldAffectBlocklikeEntities"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$explosionGriefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
    if (rule == GameRules.MOB_GRIEFING) {
      return EventHooks.canEntityGrief(this.level, this.source);
    }
    return original.call(rules, rule);
  }
}

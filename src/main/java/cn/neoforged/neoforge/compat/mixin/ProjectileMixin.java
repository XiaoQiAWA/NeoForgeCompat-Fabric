package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**  弹射物破坏方块时的破坏行为判定。 */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
  @Shadow
  public abstract @org.jspecify.annotations.Nullable Entity getOwner();

  @WrapOperation(
      method = "mayInteract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original, @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) ServerLevel level) {
    if (rule == GameRules.MOB_GRIEFING) {
      return EventHooks.canEntityGrief(level, this.getOwner());
    }
    return original.call(rules, rule);
  }
}

package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  弹射物破坏方块时的破坏行为判定。 */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
  @WrapOperation(
      method = "mayInteract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                    @Local(argsOnly = true) ServerLevel level) {
    if (rule == GameRules.MOB_GRIEFING) {
      @Nullable Entity owner = ((Projectile) (Object) this).getOwner();
      return EventHooks.canEntityGrief(level, owner);
    }
    return original.call(rules, rule);
  }
}

package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import cn.neoforged.neoforge.common.util.MobSpawnCompat;
import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 服务端实体 tick 前后广播 {@code EntityTickEvent.Pre/Post}（与 NeoForge 注入点一致），并补充生成/破坏钩子。 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
  @WrapMethod(method = "tickNonPassenger(Lnet/minecraft/world/entity/Entity;)V")
  private void neocompat$fireEntityTick(Entity entity, Operation<Void> original) {
    if (!EventHooks.fireEntityTickPre(entity).isCanceled()) {
      original.call(entity);
      EventHooks.fireEntityTickPost(entity);
    }
  }

  /**  阻止在 {@code FinalizeSpawnEvent} 中被取消的生物加入世界。 */
  @WrapMethod(method = "addFreshEntity")
  private boolean neocompat$blockCancelledSpawn(Entity entity, Operation<Boolean> original) {
    if (entity instanceof Mob mob && MobSpawnCompat.isSpawnCancelled(mob)) {
      mob.discard();
      return false;
    }
    return original.call(entity);
  }

  /**  生物爆炸的破坏行为判定。 */
  @WrapOperation(
      method = "explode",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$explodeGriefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                           @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) @Nullable Entity source) {
    if (rule == GameRules.MOB_GRIEFING) {
      return EventHooks.canEntityGrief((ServerLevel) (Object) this, source);
    }
    return original.call(rules, rule);
  }
}

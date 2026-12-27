package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.EventHooks;
import cn.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import cn.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  把 {@link Mob} 的目标切换、生成完成、转换与破坏行为桥接到兼容层事件。 */
@Mixin(Mob.class)
public abstract class MobMixin {
  @WrapMethod(method = "setTarget")
  private void neocompat$livingChangeTarget(@Nullable LivingEntity target, Operation<Void> original) {
    Mob self = (Mob) (Object) this;
    LivingChangeTargetEvent event = CommonHooks.onLivingChangeTarget(self, target, LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
    if (event.isCanceled()) {
      return;
    }
    original.call(event.getNewAboutToBeSetTarget());
  }

  @WrapMethod(method = "finalizeSpawn")
  private SpawnGroupData neocompat$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                                 EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData,
                                                 Operation<SpawnGroupData> original) {
    Mob self = (Mob) (Object) this;
    FinalizeSpawnEvent event = new FinalizeSpawnEvent(self, level, self.getX(), self.getY(), self.getZ(),
        difficulty, spawnReason, groupData, null);
    NeoForge.EVENT_BUS.post(event);
    if (event.isCanceled() || event.isSpawnCancelled()) {
      event.setSpawnCancelled(true);
      return null;
    }
    return original.call(level, event.getDifficulty(), event.getSpawnType(), event.getSpawnData());
  }

  @WrapMethod(method = "convertTo(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/ConversionParams;Lnet/minecraft/world/entity/EntitySpawnReason;Lnet/minecraft/world/entity/ConversionParams$AfterConversion;)Lnet/minecraft/world/entity/Mob;")
  private <T extends Mob> T neocompat$convertTo(EntityType<T> type, ConversionParams params,
                                                EntitySpawnReason spawnReason,
                                                ConversionParams.AfterConversion<T> afterConversion,
                                                Operation<T> original) {
    Mob self = (Mob) (Object) this;
    T result = original.call(type, params, spawnReason, afterConversion);
    if (result != null) {
      EventHooks.onLivingConvert(self, result);
    }
    return result;
  }

  /**  拾取掉落物前的破坏行为判定。 */
  @WrapOperation(
      method = "aiStep",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$pickupGriefing(GameRules rules, GameRule<?> rule, Operation<Object> original) {
    Mob self = (Mob) (Object) this;
    if (rule == GameRules.MOB_GRIEFING && self.level() instanceof ServerLevel serverLevel) {
      return EventHooks.canEntityGrief(serverLevel, self);
    }
    return original.call(rules, rule);
  }
}

package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.HarvestFarmland;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  农民村民收割作物时的破坏行为判定。 */
@Mixin(HarvestFarmland.class)
public abstract class HarvestFarmlandMixin {
  @WrapOperation(
      // (Freecode) 该名字存在两个重载，需指定 Villager 版本
      method = "checkExtraStartConditions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/villager/Villager;)Z",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
  private Object neocompat$griefing(GameRules rules, GameRule<?> rule, Operation<Object> original,
                                    @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) ServerLevel level,
                                    @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) Villager body) {
    if (rule == GameRules.MOB_GRIEFING) {
      return EventHooks.canEntityGrief(level, body);
    }
    return original.call(rules, rule);
  }
}

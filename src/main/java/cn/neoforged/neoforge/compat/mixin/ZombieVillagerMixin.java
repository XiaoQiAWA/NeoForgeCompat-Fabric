package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**  僵尸村民治愈前的转换事件。 */
@Mixin(ZombieVillager.class)
public abstract class ZombieVillagerMixin {
  @Shadow
  private int villagerConversionTime;

  @WrapOperation(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/zombie/ZombieVillager;finishConversion(Lnet/minecraft/server/level/ServerLevel;)V"))
  private void neocompat$finishConversionCheck(ZombieVillager self, net.minecraft.server.level.ServerLevel level, Operation<Void> original) {
    if (EventHooks.canLivingConvert(self, EntityTypes.VILLAGER, timer -> this.villagerConversionTime = timer)) {
      original.call(self, level);
    }
  }
}

package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/** 把 {@link Mob#setTarget} 桥接到 {@link LivingChangeTargetEvent}。 */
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
}

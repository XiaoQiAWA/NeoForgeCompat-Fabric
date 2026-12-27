package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ConversionTracker;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**  转化追踪器的转换前事件。 */
@Mixin(ConversionTracker.class)
public abstract class ConversionTrackerMixin<M extends Mob> {
  @Shadow
  @Final
  private M mob;

  @Shadow
  @Final
  private Supplier<EntityType<? extends M>> convertsTo;

  @Shadow
  @Final
  private BooleanSupplier isAfflicted;

  @Shadow
  private int conversionTime;

  @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
  private void neocompat$tick(CallbackInfo ci) {
    if (this.mob.level() instanceof ServerLevel serverLevel && this.mob.isAlive() && !this.mob.isNoAi()
        && this.isAfflicted.getAsBoolean()) {
      if (!EventHooks.canLivingConvert(this.mob, this.convertsTo.get(), timer -> this.conversionTime = timer)) {
        ci.cancel();
      }
    }
  }
}

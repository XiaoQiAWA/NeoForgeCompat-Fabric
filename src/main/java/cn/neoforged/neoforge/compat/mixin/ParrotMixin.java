package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  鹦鹉驯服事件。 */
@Mixin(Parrot.class)
public abstract class ParrotMixin {
  @ModifyExpressionValue(
      method = "mobInteract",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
  private int neocompat$mobInteract(int original, @Local(argsOnly = true) Player player) {
    if (original == 0 && EventHooks.onAnimalTame((Parrot) (Object) this, player)) {
      return 1;
    }
    return original;
  }
}

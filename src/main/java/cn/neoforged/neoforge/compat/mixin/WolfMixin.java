package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**  狼驯服事件。 */
@Mixin(Wolf.class)
public abstract class WolfMixin {
  @ModifyExpressionValue(
      method = "tryToTame",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"))
  private int neocompat$tryToTame(int original, @Local(argsOnly = true) Player player) {
    if (original == 0 && EventHooks.onAnimalTame((Wolf) (Object) this, player)) {
      return 1;
    }
    return original;
  }
}

package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.EventHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**  骨粉使用时广播 {@code BonemealEvent}。 */
@Mixin(BoneMealItem.class)
public abstract class BoneMealItemMixin {
  /**  当前 useOn 的玩家，growCrop 本身没有玩家参数。 */
  @Unique
  private static final ThreadLocal<@Nullable Player> neocompat$player = new ThreadLocal<>();

  @WrapMethod(method = "useOn")
  private static InteractionResult neocompat$useOn(UseOnContext context, Operation<InteractionResult> original) {
    Player previous = neocompat$player.get();
    neocompat$player.set(context.getPlayer());
    try {
      return original.call(context);
    } finally {
      if (previous == null) {
        neocompat$player.remove();
      } else {
        neocompat$player.set(previous);
      }
    }
  }

  @WrapMethod(method = "growCrop")
  private static boolean neocompat$growCrop(ItemStack stack, Level level, BlockPos pos, Operation<Boolean> original) {
    BlockState state = level.getBlockState(pos);
    var event = EventHooks.fireBonemealEvent(neocompat$player.get(), level, pos, state, BonemealSource.INTERACTION, stack);
    if (event.isCanceled()) {
      return event.isSuccessful();
    }
    return original.call(stack, level, pos);
  }
}

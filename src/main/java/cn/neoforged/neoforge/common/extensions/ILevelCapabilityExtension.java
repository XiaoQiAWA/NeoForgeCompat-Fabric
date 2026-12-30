package cn.neoforged.neoforge.common.extensions;

import cn.neoforged.neoforge.capabilities.BlockCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：注入到 {@link Level} 的方块能力查询扩展。 */
public interface ILevelCapabilityExtension {
  default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, C context) {
    return capability.getCapability((Level) (Object) this, pos, null, null, context);
  }

  default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, @Nullable BlockState state, C context) {
    return capability.getCapability((Level) (Object) this, pos, state, null, context);
  }

  default <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos) {
    return capability.getCapability((Level) (Object) this, pos, null, null, null);
  }

  default <T> T getCapability(BlockCapability<T, Void> capability, BlockPos pos, @Nullable BlockState state) {
    return capability.getCapability((Level) (Object) this, pos, state, null, null);
  }
}

package cn.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface IBlockCapabilityProvider<T, C extends @Nullable Object> {
    /**
     * Returns the capability, or {@code null} if not available.
     *
     * <p><b>If a previously returned capability is not valid anymore, or if a new capability is available,
     * {@code Level#invalidateCapabilities(BlockPos)} MUST be called to notify the caches (see below).</b>
     *
     * <p>Capabilities are automatically invalidated by NeoForge in the following cases:
     * <ul>
     * <li>Chunk loads and unloads.</li>
     * <li>Block entity loads and unloads.</li>
     * <li>Block entity placement and destruction.</li>
     * </ul>
     * In ALL other cases, it is the <b>responsibility of the modder</b> to call {@code Level#invalidateCapabilities(BlockPos)}.
     *
     * @param level       The level.
     * @param pos         The position.
     * @param state       The block state.
     * @param blockEntity The block entity, if present. {@code null} means that there is no block entity at the target position.
     * @param context     Extra context, capability-dependent.
     */
    @Nullable
    T getCapability(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity, C context);
}
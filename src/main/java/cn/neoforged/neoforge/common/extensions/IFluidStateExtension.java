package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：注入到 {@link FluidState} 的扩展接口。
 *
 * <p>注意：NeoForge 原版补丁为液体增加了寻路/ hydrate 相关钩子，
 * 这些钩子在原版 26.4 上并不存在，兼容层只保留与原版兼容的部分；
 * 寻路相关方法保留签名但回退为原版行为（返回 {@code null} 表示走原版逻辑）。</p>
 */
public interface IFluidStateExtension {
    private FluidState self() {
        return (FluidState) this;
    }

    /**
     * 寻路时该液体的路径类型；返回 {@code null} 表示走原版行为。
     */
    @Nullable
    default PathType getBlockPathType(BlockGetter level, BlockPos pos, @Nullable Mob mob, boolean canFluidLog) {
        return null;
    }

    /**
     * 寻路实体相邻液体的路径类型；返回 {@code null} 表示走原版行为。
     */
    @Nullable
    default PathType getAdjacentBlockPathType(BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
        return null;
    }

    /**
     * 该液体能否 hydrate 给定方块。原版 26.4 无此钩子，回退为方块自身逻辑。
     */
    default boolean canHydrate(BlockGetter getter, BlockState source, BlockPos sourcePos) {
        return false;
    }

    /**
     * 该液体能否熄灭火。原版 26.4 无此钩子。
     */
    default boolean canExtinguish(BlockGetter getter, BlockPos pos) {
        return true;
    }
}

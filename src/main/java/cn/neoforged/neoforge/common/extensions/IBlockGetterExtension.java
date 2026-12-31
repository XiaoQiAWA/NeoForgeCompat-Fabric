package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LightChunk;
import cn.neoforged.neoforge.common.world.AuxiliaryLightManager;
import cn.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

public interface IBlockGetterExtension {
    /**
     * Get the {@link AuxiliaryLightManager} of the chunk containing the given {@link BlockPos}.
     * <p>
     * The light manager must be used to hold light values controlled by dynamic data from {@link BlockEntity}s
     * to ensure access to the light data is thread-safe and the data is available during chunk load from disk
     * where {@code BlockEntity}s are not yet added to the chunk.
     *
     * @param pos The position for whose containing chunk the light manager is requested
     * @return the light manager or {@code null} if the chunk is not accessible ({@link ChunkSource#getChunkForLighting(int, int)}
     *         returned {@code null}) or the given implementation of {@link BlockGetter} does not implement {@link #getAuxLightManager(ChunkPos)}
     */
    @Nullable
    @ApiStatus.NonExtendable
    default AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
        return getAuxLightManager(ChunkPos.containing(pos));
    }

    /**
     * Get the {@link AuxiliaryLightManager} of the chunk at the given {@link ChunkPos}.
     * <p>
     * The light manager must be used to hold light values controlled by dynamic data from {@link BlockEntity}s
     * to ensure access to the light data is thread-safe and the data is available during chunk load from disk
     * where {@code BlockEntity}s are not yet added to the chunk.
     *
     * @param pos The position of the chunk from which the light manager is requested
     * @return the light manager or {@code null} if the chunk is not accessible ({@link ChunkSource#getChunkForLighting(int, int)}
     *         returned {@code null}) or the given implementation of {@link BlockGetter} does not implement this method
     */
    @Nullable
    default AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
        // 兼容层：原版 26.4 无辅助光照管理器，始终返回 null（走原版光照逻辑）
        return null;
    }

    /**
     * Retrieves model data for a block at the given position.
     *
     * @param pos the position to query
     * @return the model data at this position, or {@link ModelData#EMPTY} if none exists
     */
    default ModelData getModelData(BlockPos pos) {
        return ModelData.EMPTY;
    }
}

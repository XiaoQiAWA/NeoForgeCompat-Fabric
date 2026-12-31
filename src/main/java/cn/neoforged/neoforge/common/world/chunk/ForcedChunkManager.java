package cn.neoforged.neoforge.common.world.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Set;

/**
 * NeoForge 兼容层：强制加载区块管理桩。
 *
 * <p>Fabric 上使用原版自身的强制加载机制（/forceload），此处仅保留 API 形状。</p>
 */
public final class ForcedChunkManager {
  /**
   * NeoForge 兼容层：票证跟踪器。
   *
   * @param <T> 票证所有者类型（BlockPos 或 UUID）
   */
  public interface TicketTracker<T extends Comparable<? super T>> {
    /** 获取该所有者拥有的强制区块。 */
    Set<Long> getTrackedChunks(T owner);

    /** 移除该所有者的全部票证。 */
    void removeAll(T owner);

    /** 移除单个强制区块票证。 */
    void removeTicket(T owner, long chunkKey, boolean forceNaturalSpawning);
  }

  private ForcedChunkManager() {
  }

  /** 该坐标所在区块是否被强制加载。 */
  public static boolean isForcedChunk(Level level, BlockPos pos) {
    return level.hasChunkAt(pos);
  }

  /** 强制加载指定方块位置所在区块。 */
  public static void addBlockForcedChunk(Level level, BlockPos pos) {
    level.getChunkAt(pos).setLoaded(true);
  }

  /** 取消强制加载。 */
  public static void removeBlockForcedChunk(Level level, BlockPos pos) {
    level.getChunkAt(pos).setLoaded(false);
  }

  /** 该实体所在区块是否被强制加载。 */
  public static boolean isForcedChunk(Level level, Entity entity) {
    return entity != null && level.hasChunkAt(entity.blockPosition());
  }

  /** 获取世界内所有强制加载的区块。 */
  public static Set<BlockPos> getBlockForcedChunks(Level level) {
    return Set.of();
  }

  /** 获取强制加载的实体集合。 */
  public static Set<Entity> getEntityForcedChunks() {
    return Set.of();
  }
}

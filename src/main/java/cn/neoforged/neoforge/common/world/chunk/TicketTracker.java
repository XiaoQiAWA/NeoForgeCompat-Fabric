package cn.neoforged.neoforge.common.world.chunk;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Set;

/**
 * NeoForge 兼容层：票证跟踪桩。
 *
 * <p>Fabric 上使用原版自身的票证系统，此类仅保留 API 形状。</p>
 */
public final class TicketTracker {
  /** 获取世界内被跟踪的区块。 */
  public static Set<ChunkPos> getTrackedChunks(Level level) {
    return Set.of();
  }

  private TicketTracker() {
  }
}
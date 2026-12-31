package cn.neoforged.neoforge.common.world.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

/**
 * NeoForge 兼容层：票证控制器。
 *
 * <p>NeoForge 原版通过 ForcedChunkManager 管理强制票证；
 * 原版 26.4 用自身 TicketType.FORCED 机制，兼容层直接委托原版。</p>
 */
public class TicketController {
    private final Identifier id;

    public TicketController(Identifier id) {
        this.id = id;
    }

    /**
     * 强制加载（或取消强制加载）给定区块。
     *
     * @param level                服务器世界
     * @param owner                票证所有者（方块位置）
     * @param chunkX               区块 X
     * @param chunkZ               区块 Z
     * @param add                  {@code true} 强制，{@code false} 取消
     * @param forceNaturalSpawning 是否允许自然刷怪（兼容层忽略）
     * @return 是否成功
     */
    public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean forceNaturalSpawning) {
        net.minecraft.world.level.ChunkPos pos = new net.minecraft.world.level.ChunkPos(chunkX, chunkZ);
        if (add) {
            level.getChunkSource().addTicketWithRadius(TicketType.FORCED, pos, 0);
        } else {
            level.getChunkSource().removeTicketWithRadius(TicketType.FORCED, pos, 0);
        }
        return true;
    }

    /**
     * 以实体 UUID 为票证所有者强制加载区块。
     */
    public boolean forceChunk(ServerLevel level, Entity owner, int chunkX, int chunkZ, boolean add, boolean forceNaturalSpawning) {
        return forceChunk(level, owner.getUUID(), chunkX, chunkZ, add, forceNaturalSpawning);
    }

    /**
     * 以给定 UUID 为票证所有者强制加载区块。
     *
     * @param ticking 兼容层忽略（原版强制票证始终完整 tick）
     */
    public boolean forceChunk(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        net.minecraft.world.level.ChunkPos pos = new net.minecraft.world.level.ChunkPos(chunkX, chunkZ);
        if (add) {
            level.getChunkSource().addTicketWithRadius(TicketType.FORCED, pos, 0);
        } else {
            level.getChunkSource().removeTicketWithRadius(TicketType.FORCED, pos, 0);
        }
        return true;
    }
}

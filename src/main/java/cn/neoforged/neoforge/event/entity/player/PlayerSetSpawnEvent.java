package cn.neoforged.neoforge.event.entity.player;

import cn.neoforged.bus.api.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

public class PlayerSetSpawnEvent extends Event {
    private final ServerPlayer player;
    @Nullable
    private final ServerLevel spawnLevel;
    @Nullable
    private final BlockPos newSpawn;
    private final boolean forced;

    public PlayerSetSpawnEvent(ServerPlayer player, @Nullable RespawnConfig respawnConfig) {
        this.player = player;
        // 兼容层：原版 26.4 的 getDimensionOrDefault 是 private；直接读 respawnData
        if (respawnConfig != null) {
            ResourceKey<Level> dimension = respawnConfig.respawnData().dimension();
            this.spawnLevel = player.level().getServer().getLevel(dimension);
            this.newSpawn = respawnConfig.respawnData().pos();
            this.forced = respawnConfig.forced();
        } else {
            this.spawnLevel = null;
            this.newSpawn = null;
            this.forced = false;
        }
    }

    public ServerPlayer getPlayer() {
        return player;
    }

    public boolean isForced() {
        return forced;
    }

    @Nullable
    public ServerLevel getSpawnLevel() {
        return spawnLevel;
    }

    @Nullable
    public BlockPos getNewSpawn() {
        return newSpawn;
    }
}
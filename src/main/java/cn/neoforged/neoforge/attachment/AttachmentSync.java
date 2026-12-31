package cn.neoforged.neoforge.attachment;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.common.extensions.IEntityExtension;
import cn.neoforged.neoforge.network.PacketDistributor;
import cn.neoforged.neoforge.network.payload.SyncAttachmentPayload;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;

import java.util.ArrayList;
import java.util.List;

/**
 * NeoForge 兼容层：附件网络同步。
 *
 * <p>NeoForge 的完整附件同步依赖自定义 payload 集合；Fabric 侧复用既有的
 * {@link SyncAttachmentPayload}（实体附件）完成同一语义：服务端在
 * {@code setData}/{@code removeData}/{@code syncData} 时把变化广播给追踪者，
 * 客户端收到后写回本地 holder。</p>
 */
public final class AttachmentSync {
    /**
     * NeoForge 兼容层：已同步附件类型注册表。
     *
     * <p>NeoForge 原版把带同步处理器的附件类型注册到专用注册表以便网络编解码；
     * 兼容层创建一个真实的 MappedRegistry 供网络编解码使用。</p>
     */
    public static final net.minecraft.core.MappedRegistry<AttachmentType<?>> SYNCED_ATTACHMENT_TYPES =
            new net.minecraft.core.MappedRegistry<>(
                    cn.neoforged.neoforge.registries.NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
                    com.mojang.serialization.Lifecycle.stable());

    private AttachmentSync() {}

    /** 判断该附件类型是否声明了同步。 */
    public static boolean isSynced(AttachmentType<?> type) {
        return type.syncHandler != null;
    }

    /**
     * Syncs the update (possibly removal) of a single attachment type of an entity.
     */
    public static void syncEntityUpdate(Entity entity, AttachmentType<?> type) {
        if (type.syncHandler == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        var players = new ArrayList<ServerPlayer>(serverLevel.players());
        if (entity instanceof ServerPlayer serverPlayer) {
            // Players do not track themselves
            players.add(serverPlayer);
        }
        syncUpdate(entity, type, players);
    }

    /**
     * Syncs the update (possibly removal) of a single attachment type to a list of players.
     */
    private static <T> void syncUpdate(Entity holder, AttachmentType<T> type, List<ServerPlayer> players) {
        Identifier id = NeoForgeRegistrationBridge.getAttachmentTypeId(type);
        if (id == null) {
            return;
        }
        var existingData = ((IEntityExtension) holder).getExistingDataOrNull(type);
        SyncAttachmentPayload payload = existingData != null
                ? new SyncAttachmentPayload(id, holder.getId(), false, existingData)
                : new SyncAttachmentPayload(id, holder.getId(), true, null);
        for (var player : players) {
            if (type.syncHandler.sendToPlayer(holder, player)) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }
    }

    /** Level/BlockEntity/Chunk 附件同步在 Fabric 上暂不支持（无对应追踪机制）。 */
    public static void syncLevelUpdate(ServerLevel level, AttachmentType<?> type) {
        // no-op on Fabric
    }

    public static void syncSessionUpdate(MinecraftServer server, SessionData holder, AttachmentType<?> type) {
        // no-op on Fabric: session attachments are server-local
    }
}
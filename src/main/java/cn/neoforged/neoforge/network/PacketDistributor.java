package cn.neoforged.neoforge.network;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;

/** NeoForge 兼容层：服务端发包工具。 */
public final class PacketDistributor {
  private PacketDistributor() {
  }

  // (DeepSeek) 26.4: 补齐 NeoForge PacketDistributor 的客户端发包入口；ClientPlayNetworking 只在客户端调用时才会被加载
  public static void sendToServer(CustomPacketPayload payload) {
    net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(payload);
  }

  // (DeepSeek) 26.4: 向当前服务器上的所有玩家广播（对应 NeoForge PacketDistributor.sendToAllPlayers）
  public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... payloads) {
    if (ServerHolder.SERVER == null) {
      return;
    }
    for (ServerPlayer player : PlayerLookup.all(ServerHolder.SERVER)) {
      sendToPlayer(player, payload, payloads);
    }
  }

  // (DeepSeek) 26.4: 由服务端生命周期事件维护的服务器引用，供广播使用
  private static final class ServerHolder {
    private static volatile net.minecraft.server.MinecraftServer SERVER;

    static {
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(server -> SERVER = server);
      net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> SERVER = null);
    }
  }

  public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    ServerPlayNetworking.send(player, payload);
    for (CustomPacketPayload extra : payloads) {
      ServerPlayNetworking.send(player, extra);
    }
  }

  public static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos pos, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
      sendToPlayer(player, payload, payloads);
    }
  }

  public static void sendToPlayersTrackingEntity(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
      sendToPlayer(player, payload, payloads);
    }
  }

  public static void sendToPlayersTrackingEntityAndSelf(Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
      sendToPlayer(player, payload, payloads);
    }
    if (entity instanceof ServerPlayer serverPlayer) {
      sendToPlayer(serverPlayer, payload, payloads);
    }
  }
}

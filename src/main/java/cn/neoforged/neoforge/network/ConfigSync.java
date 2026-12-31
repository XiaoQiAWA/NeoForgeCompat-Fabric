package cn.neoforged.neoforge.network;

import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * NeoForge 兼容层：配置同步任务。
 *
 * <p>Fabric 上配置同步走 fabric-api 的 network entity / payload 机制，
 * 此类仅保留 NeoForge 任务 API 形状。</p>
 */
public final class ConfigSync {
  /** 完成当前配置任务。 */
  public static void finishCurrentTask(Object type) {
  }

  /** 客户端接收到的配置文件变更回调。 */
  public static Consumer<CustomPacketPayload> getPayloadConsumer() {
    return payload -> {
    };
  }

  private ConfigSync() {
  }
}
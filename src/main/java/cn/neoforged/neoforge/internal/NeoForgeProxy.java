package cn.neoforged.neoforge.internal;

/**
 * NeoForge 兼容层：代理桩（Fabric 无 NeoForge 代理概念）。
 */
public interface NeoForgeProxy {
  /** 客户端侧初始化。 */
  default void clientSetup() {
  }

  /** 服务端侧初始化。 */
  default void serverAboutToStart() {
  }
}
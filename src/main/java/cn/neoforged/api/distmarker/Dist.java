package cn.neoforged.api.distmarker;

/** NeoForge 兼容层：物理端枚举。 */
public enum Dist {
  CLIENT,
  DEDICATED_SERVER;

  /**  是否为物理客户端。 */
  public boolean isClient() {
    return this == CLIENT;
  }

  /**  是否为专用服务端。 */
  public boolean isDedicatedServer() {
    return this == DEDICATED_SERVER;
  }
}

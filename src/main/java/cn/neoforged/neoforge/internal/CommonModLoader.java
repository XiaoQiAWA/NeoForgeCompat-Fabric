package cn.neoforged.neoforge.internal;

/** NeoForge 兼容层：通用模组装载桩（Fabric 无分层装载）。 */
public class CommonModLoader {
  /** 是否已完成通用装载。 */
  protected static boolean loaded;

  public static boolean isLoaded() {
    return loaded;
  }

  protected static void markLoaded() {
    loaded = true;
  }
}
package cn.neoforged.neoforge.client;

/**
 * NeoForge 兼容层：自定义云层渲染桩。
 *
 * <p>Fabric 上使用原版自身云层渲染，此类仅保留 API 形状。</p>
 */
public final class CustomCloudsRenderer {
  /** 云层渲染是否启用。 */
  public static boolean enabled = false;

  private CustomCloudsRenderer() {
  }
}
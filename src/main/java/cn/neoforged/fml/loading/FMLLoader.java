package cn.neoforged.fml.loading;

import cn.neoforged.api.distmarker.Dist;
import net.fabricmc.loader.api.FabricLoader;

/** 兼容层：NeoForge 的加载器入口。 */
public final class FMLLoader {
  private static final FMLLoader CURRENT = new FMLLoader();

  private FMLLoader() {}

  public static FMLLoader getCurrent() {
    return CURRENT;
  }

  /**  当前物理端。 */
  public static Dist getDist() {
    return FMLEnvironment.dist;
  }

  /** 是否处于生产环境。 */
  /** {@return 游戏目录（NeoForge 兼容 API）} */
  public java.nio.file.Path getGameDir() {
    return cn.neoforged.fml.loading.FMLPaths.GAMEDIR.get();
  }

  public static boolean isProduction() {
    return !FabricLoader.getInstance().isDevelopmentEnvironment();
  }

  /** 是否处于开发环境。 */
  public static boolean isDevelopment() {
    return FabricLoader.getInstance().isDevelopmentEnvironment();
  }
}

package cn.neoforged.fml.loading;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.function.Supplier;

/**  NeoForge 兼容层：常用路径。映射到 Fabric 的目录结构。 */
public final class FMLPaths {
  public static final Supplier<Path> GAMEDIR = () -> FabricLoader.getInstance().getGameDir();
  public static final Supplier<Path> CONFIGDIR = () -> FabricLoader.getInstance().getConfigDir();
  public static final Supplier<Path> MODSDIR = () -> GAMEDIR.get().resolve("mods");

  /** {@return 游戏目录（NeoForge 兼容 API）} */
  public static Path getGameDir() {
    return GAMEDIR.get();
  }

  private FMLPaths() {
  }
}

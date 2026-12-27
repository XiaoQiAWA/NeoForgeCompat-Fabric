package cn.neoforged.fml.config;

import cn.neoforged.neoforge.common.ModConfigSpec;

import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantLock;

/**  NeoForge 兼容层：已注册的模组配置。 */
public class ModConfig {
  public enum Type {
    /** 仅服务端读取、不同步的本地配置。 */
    LOCAL,
    COMMON,
    CLIENT,
    /** 由服务端同步给客户端的配置。 */
    SYNCED,
    SERVER,
    STARTUP
  }

  private final Type type;
  private final ModConfigSpec spec;
  private final String modId;
  private Path fullPath;
  // 供 ForgeBackedConfig 通过反射加锁
  private final ReentrantLock lock = new ReentrantLock();

  public ModConfig(Type type, String modId, ModConfigSpec spec, Path fullPath) {
    this.type = type;
    this.modId = modId;
    this.spec = spec;
    this.fullPath = fullPath;
  }

  public Type getType() {
    return type;
  }

  public ModConfigSpec getSpec() {
    return spec;
  }

  public String getModId() {
    return modId;
  }

  public Path getFullPath() {
    return fullPath;
  }

  public void setFullPath(Path fullPath) {
    this.fullPath = fullPath;
  }
}

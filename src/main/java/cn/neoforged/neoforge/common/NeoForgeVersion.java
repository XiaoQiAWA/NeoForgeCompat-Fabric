package cn.neoforged.neoforge.common;

/** NeoForge 兼容层：版本信息桩。 */
public final class NeoForgeVersion {
  public static final String VERSION = "26.4";
  public static final String BUILD_TIME = "0";
  private static volatile String serverStatus = "legacy";

  public static String getVersion() {
    return VERSION;
  }

  /** 与服务器版本检查结果：OK / LEGACY / OUTDATED 等。 */
  public static String getServerStatus() {
    return serverStatus;
  }

  public static void setServerStatus(String status) {
    serverStatus = status;
  }

  public static boolean checkVersion(String clientVersion, String serverVersion) {
    return clientVersion.equals(serverVersion);
  }

  private NeoForgeVersion() {
  }
}
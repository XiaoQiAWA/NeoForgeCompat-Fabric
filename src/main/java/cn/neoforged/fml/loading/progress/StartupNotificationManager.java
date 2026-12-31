package cn.neoforged.fml.loading.progress;

import java.util.function.Consumer;

/** NeoForge 兼容层：启动通知桩（Fabric 无早期加载屏）。 */
public final class StartupNotificationManager {
  private static final java.util.List<String> MESSAGES = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

  public static void addMessage(String message) {
    MESSAGES.add(message);
  }

  public static void addMessage(String message, Consumer<String> onUpdate) {
    MESSAGES.add(message);
  }

  /** 装载阶段进度消息（NeoForge RegistryManager 装载时使用）。 */
  public static void modLoaderMessage(String message) {
    MESSAGES.add(message);
  }

  public static java.util.List<String> getMessages() {
    return java.util.List.copyOf(MESSAGES);
  }

  public static void reset() {
    MESSAGES.clear();
  }

  private StartupNotificationManager() {
  }
}
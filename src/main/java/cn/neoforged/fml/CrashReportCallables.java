package cn.neoforged.fml;

import java.util.function.Supplier;

/** NeoForge 兼容层：崩溃报告附加信息注册。 */
public interface CrashReportCallables {
  void registerCrashCallable(String header, Supplier<String> report);

  static void injectCrashCallable(String header, Supplier<String> report) {
    // 桩：Fabric 无统一崩溃报告扩展点
  }
}
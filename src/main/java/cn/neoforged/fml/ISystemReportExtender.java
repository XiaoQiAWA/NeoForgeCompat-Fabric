package cn.neoforged.fml;

/** NeoForge 兼容层：系统报告扩展桩。 */
public interface ISystemReportExtender {
  void extendSystemReport(SystemReportAppender appender);

  interface SystemReportAppender {
    void setDetail(String key, String value);
  }
}
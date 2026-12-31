package cn.neoforged.fml;

/** NeoForge 兼容层：模组装载问题记录。 */
public record ModLoadingIssue(Severity severity, String modId, String message, Throwable cause) {
  public enum Severity {
    WARNING,
    ERROR
  }

  public static ModLoadingIssue warning(String message, String modId) {
    return new ModLoadingIssue(Severity.WARNING, modId, message, null);
  }

  public static ModLoadingIssue error(String message, String modId) {
    return new ModLoadingIssue(Severity.ERROR, modId, message, null);
  }

  public static ModLoadingIssue error(String message, String modId, Throwable cause) {
    return new ModLoadingIssue(Severity.ERROR, modId, message, cause);
  }
}
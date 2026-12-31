package cn.neoforged.fml;

import cn.neoforged.fml.ModContainer;

import javax.annotation.Nullable;

/** NeoForge 兼容层：模组装载异常。 */
public class ModLoadingException extends RuntimeException {
  private final String modId;
  private final String errorStage;
  private final String i18nMessage;
  @Nullable
  private final Object[] args;

  public ModLoadingException(String modId, String errorStage, String i18nMessage, @Nullable Throwable cause, @Nullable Object... args) {
    super("Mod error: " + modId + " (" + errorStage + "): " + i18nMessage, cause);
    this.modId = modId;
    this.errorStage = errorStage;
    this.i18nMessage = i18nMessage;
    this.args = args;
  }

  public ModLoadingException(ModContainer container, String errorStage, String i18nMessage, @Nullable Throwable cause, @Nullable Object... args) {
    this(container.getModId(), errorStage, i18nMessage, cause, args);
  }

  public String getModId() {
    return modId;
  }

  public String getErrorStage() {
    return errorStage;
  }

  public String getI18nMessage() {
    return i18nMessage;
  }

  @Nullable
  public Object[] getArgs() {
    return args;
  }
}
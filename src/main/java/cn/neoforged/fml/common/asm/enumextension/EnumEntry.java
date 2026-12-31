package cn.neoforged.fml.common.asm.enumextension;

/**
 * NeoForge 兼容层：可扩展枚举条目。
 *
 * <p>Fabric 上枚举扩展不做字节码注入，仅保留元数据描述。</p>
 */
public class EnumEntry {
  private final String enumClassName;
  private final String name;
  private final int ordinal;

  public EnumEntry(String enumClassName, String name, int ordinal) {
    this.enumClassName = enumClassName;
    this.name = name;
    this.ordinal = ordinal;
  }

  public String enumClassName() {
    return enumClassName;
  }

  public String name() {
    return name;
  }

  public int ordinal() {
    return ordinal;
  }
}
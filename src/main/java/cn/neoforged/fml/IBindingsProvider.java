package cn.neoforged.fml;

/** NeoForge 兼容层：绑定提供者桩（FML 与 NeoForge 的桥）。 */
public interface IBindingsProvider {
  String getMcVersion();

  String getLoaderVersion();
}
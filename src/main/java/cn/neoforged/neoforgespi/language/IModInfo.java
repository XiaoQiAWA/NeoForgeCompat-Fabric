package cn.neoforged.neoforgespi.language;

import java.util.List;
import java.util.Map;

/** NeoForge 兼容层：模组元数据接口（桥接 Fabric ModMetadata）。 */
public interface IModInfo {
  String getModId();

  String getDisplayName();

  String getDescription();

  String getVersion();

  List<String> getAuthors();

  Map<String, Object> getModProperties();
}
package cn.neoforged.neoforge.common.world;

import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import org.jspecify.annotations.Nullable;

/**
 *  NeoForge 兼容层：环境属性映射构建器，提供读取已有条目的能力。
 */
public final class EnvironmentAttributeMapBuilder extends EnvironmentAttributeMap.Builder {
  public static EnvironmentAttributeMapBuilder copyOf(EnvironmentAttributeMap map) {
    EnvironmentAttributeMapBuilder builder = new EnvironmentAttributeMapBuilder();
    builder.putAll(map);
    return builder;
  }

  private EnvironmentAttributeMapBuilder() {
  }

  @SuppressWarnings("unchecked")
  public <V> EnvironmentAttributeMap.@Nullable Entry<V, ?> get(EnvironmentAttribute<V> attribute) {
    return (EnvironmentAttributeMap.Entry<V, ?>) this.entries.get(attribute);
  }
}

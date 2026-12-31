package cn.neoforged.neoforge.client.model;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：模型解析器接口。
 */
public interface Resolver {
  /** 按标识符解析模型。 */
  @Nullable
  Object resolve(Identifier location);
}

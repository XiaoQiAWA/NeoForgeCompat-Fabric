package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.resources.Identifier;

/**
 * NeoForge 兼容层：ModelProvider 扩展。
 *
 * <p>NeoForge 原版在 ModelProvider 上添加 modId 字段；
 * 原版 26.4 无此字段，兼容层使用默认命名空间。</p>
 */
public interface IModelProviderExtension {
    default Identifier modLocation(String modelPath) {
        return Identifier.withDefaultNamespace(modelPath);
    }

    default Identifier mcLocation(String modelPath) {
        return Identifier.withDefaultNamespace(modelPath);
    }
}

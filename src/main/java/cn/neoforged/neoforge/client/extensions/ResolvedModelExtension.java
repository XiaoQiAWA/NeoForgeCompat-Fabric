package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.util.context.ContextMap;
import org.jspecify.annotations.Nullable;

/**
 * Extension for {@link ResolvedModel}.
 */
public interface ResolvedModelExtension {
    private ResolvedModel self() {
        return (ResolvedModel) this;
    }

    /**
     * Resolves additional properties by walking the model child-parent chain,
     * and calling {@link UnbakedModelExtension#fillAdditionalProperties(ContextMap.Builder)}.
     */
    static ContextMap findTopAdditionalProperties(ResolvedModel topModel) {
        var builder = ContextMap.builder();
        fillAdditionalProperties(topModel, builder);
        return builder.build();
    }

    private static void fillAdditionalProperties(@Nullable ResolvedModel model, ContextMap.Builder propertiesBuilder) {
        if (model != null) {
            fillAdditionalProperties(model.parent(), propertiesBuilder);
            // 兼容层：wrapped() 返回原版 UnbakedModel；附加属性走 UnbakedModelExtension
            if (model.wrapped() instanceof UnbakedModelExtension extension) {
                extension.fillAdditionalProperties(propertiesBuilder);
            }
        }
    }

    default ContextMap getTopAdditionalProperties() {
        return findTopAdditionalProperties(self());
    }
}

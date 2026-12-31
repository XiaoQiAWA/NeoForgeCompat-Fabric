package cn.neoforged.neoforge.client.extensions;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.function.UnaryOperator;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TexturedModel;

/**
 * NeoForge 兼容层：TexturedModel 扩展。
 *
 * <p>NeoForge 原版在 TexturedModel 上添加 updateTemplate；
 * 原版 26.4 构造器是私有的，兼容层用反射重建。</p>
 */
public interface ITexturedModelExtension {
    /**
     * 返回持有修改后 {@link ModelTemplate} 的新 TexturedModel。
     */
    default TexturedModel updateTemplate(UnaryOperator<ModelTemplate> modifier) {
        try {
            Constructor<TexturedModel> ctor = TexturedModel.class.getDeclaredConstructor(
                    net.minecraft.client.data.models.model.TextureMapping.class, ModelTemplate.class);
            ctor.setAccessible(true);
            return ctor.newInstance(self().getMapping(), modifier.apply(self().getTemplate()));
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("Failed to rebuild TexturedModel", e);
        }
    }

    private TexturedModel self() {
        return (TexturedModel) this;
    }

    interface ProviderExtension {
        /**
         * 返回一个修改底层 {@link ModelTemplate} 的新 provider。
         */
        default TexturedModel.Provider updateTemplate(UnaryOperator<ModelTemplate> modifier) {
            // 兼容层：updateTemplate 是扩展方法，需转型后调用
            return block -> ((ITexturedModelExtension) self().get(block)).updateTemplate(modifier);
        }

        private TexturedModel.Provider self() {
            return (TexturedModel.Provider) this;
        }
    }
}

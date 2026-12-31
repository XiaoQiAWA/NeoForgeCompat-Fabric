package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererMap;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;

/**
 * NeoForge 兼容层：FeatureRenderDispatcher 收集所有 FeatureRenderer 时触发，
 * 允许为自定义 SubmitNode 注册渲染器。
 */
public final class RegisterFeatureRenderersEvent extends Event {
    private final FeatureRendererMap featureRenderers;

    public RegisterFeatureRenderersEvent(FeatureRendererMap featureRenderers) {
        this.featureRenderers = featureRenderers;
    }

    /** 为引用给定 FeatureRendererType 的 SubmitNode 注册渲染器；重复注册会抛出异常。 */
    public <S extends SubmitNode> void register(FeatureRendererType<S> type, FeatureRenderer<S> renderer) {
        if (this.featureRenderers.get(type) != null) {
            throw new IllegalStateException("Duplicate renderer registration for " + type);
        }
        this.featureRenderers.put(type, renderer);
    }
}

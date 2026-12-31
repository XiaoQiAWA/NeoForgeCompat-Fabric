package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.neoforge.client.gui.PictureInPictureRendererRegistration;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

/**
 * NeoForge 兼容层：注册自定义画中画渲染器（UI 内的专用渲染）的事件。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public final class RegisterPictureInPictureRenderersEvent extends Event implements IModBusEvent {
    private final List<PictureInPictureRendererRegistration<?>> renderers;

    public RegisterPictureInPictureRenderersEvent(List<PictureInPictureRendererRegistration<?>> renderers) {
        this.renderers = renderers;
    }

    /** 注册自定义画中画渲染器工厂。 */
    public <T extends PictureInPictureRenderState> void register(Class<T> stateClass, Supplier<PictureInPictureRenderer<T>> factory) {
        this.renderers.add(new PictureInPictureRendererRegistration<>(stateClass, factory));
    }
}

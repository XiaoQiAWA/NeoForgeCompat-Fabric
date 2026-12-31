package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.debug.DebugRenderer;

/**
 * NeoForge 兼容层：注册自定义 {@link DebugRenderer.SimpleDebugRenderer} 的事件。
 *
 * <p>在 {@code DebugRenderer#refreshRendererList()} 期间、模组事件总线上触发。</p>
 */
public final class RegisterDebugRenderersEvent extends Event implements IModBusEvent {
    private final Consumer<Function<Minecraft, DebugRenderer.SimpleDebugRenderer>> registrar;

    public RegisterDebugRenderersEvent(Consumer<Function<Minecraft, DebugRenderer.SimpleDebugRenderer>> registrar) {
        this.registrar = registrar;
    }

    /** 注册给定工厂构造的调试渲染器。 */
    public void register(Function<Minecraft, DebugRenderer.SimpleDebugRenderer> factory) {
        registrar.accept(factory);
    }

    /** 注册给定的调试渲染器实例。 */
    public void register(DebugRenderer.SimpleDebugRenderer renderer) {
        register(client -> renderer);
    }
}

package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;

/**
 * NeoForge 兼容层：启动期间配置主渲染目标时触发。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class ConfigureMainRenderTargetEvent extends Event implements IModBusEvent {
    private boolean enableStencil;

    /** {@return 是否已请求在主渲染目标上启用模板缓冲} */
    public boolean isStencilEnabled() {
        return this.enableStencil;
    }

    /** 为主渲染目标启用模板缓冲。 */
    public void enableStencil() {
        this.enableStencil = true;
    }
}

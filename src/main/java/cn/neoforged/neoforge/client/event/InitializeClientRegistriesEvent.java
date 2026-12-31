package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;

/**
 * NeoForge 兼容层：Minecraft 初始化与 datagen 启动期间触发，允许初始化自定义的客户端专用“注册表”。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public final class InitializeClientRegistriesEvent extends Event implements IModBusEvent {
    public InitializeClientRegistriesEvent() {}
}

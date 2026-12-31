package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：客户端成功完成资源加载/重载后触发。
 *
 * <p>客户端首次启动时，该事件在资源加载之后、初始界面建立之前、首个 ClientTickEvent 之前触发。</p>
 */
public class ClientResourceLoadFinishedEvent extends Event {
    private final boolean initial;

    public ClientResourceLoadFinishedEvent(boolean initial) {
        this.initial = initial;
    }

    /** {@return 完成的重载是否为客户端的初次资源加载} */
    public boolean isInitial() {
        return initial;
    }
}

package cn.neoforged.neoforge.client.event.lifecycle;

import cn.neoforged.bus.api.Event;
import net.minecraft.client.Minecraft;

/** NeoForge 兼容层：客户端生命周期事件的基类。 */
public abstract class ClientLifecycleEvent extends Event {
    protected final Minecraft client;

    public ClientLifecycleEvent(Minecraft client) {
        this.client = client;
    }

    public Minecraft getClient() {
        return client;
    }
}

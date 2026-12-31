package cn.neoforged.neoforge.client.event.lifecycle;

import net.minecraft.client.Minecraft;

/**
 * NeoForge 兼容层：客户端首次 tick 之前触发。
 *
 * <p>此时加载覆盖层仍在显示，资源重载大概率尚未结束。</p>
 */
public class ClientStartedEvent extends ClientLifecycleEvent {
    public ClientStartedEvent(Minecraft client) {
        super(client);
    }
}

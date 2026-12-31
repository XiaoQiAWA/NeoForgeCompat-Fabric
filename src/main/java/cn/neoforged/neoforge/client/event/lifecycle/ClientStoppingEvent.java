package cn.neoforged.neoforge.client.event.lifecycle;

import net.minecraft.client.Minecraft;

/**
 * NeoForge 兼容层：客户端开始有序关闭时触发，早于 {@link ClientStoppedEvent}。
 */
public class ClientStoppingEvent extends ClientLifecycleEvent {
    public ClientStoppingEvent(Minecraft client) {
        super(client);
    }
}

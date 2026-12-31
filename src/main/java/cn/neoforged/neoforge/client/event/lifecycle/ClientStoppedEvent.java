package cn.neoforged.neoforge.client.event.lifecycle;

import net.minecraft.client.Minecraft;

/**
 * NeoForge 兼容层：在 {@link ClientStoppingEvent} 之后、客户端完全关闭时触发。
 */
public class ClientStoppedEvent extends ClientLifecycleEvent {
    public ClientStoppedEvent(Minecraft client) {
        super(client);
    }
}

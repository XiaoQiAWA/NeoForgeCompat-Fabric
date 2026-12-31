package cn.neoforged.neoforge.common.extensions;

import net.minecraft.network.protocol.PacketFlow;

/**
 * NeoForge 兼容层：{@link PacketFlow} 扩展。
 *
 * <p>PacketFlow 是枚举，无法注入接口；兼容层提供静态工具方法。</p>
 */
public final class IPacketFlowExtension {
    /**
     * {@return 该方向是否为客户端bound}
     */
    public static boolean isClientbound(PacketFlow flow) {
        return flow == PacketFlow.CLIENTBOUND;
    }

    /**
     * {@return 该方向是否为服务端bound}
     */
    public static boolean isServerbound(PacketFlow flow) {
        return flow == PacketFlow.SERVERBOUND;
    }

    private IPacketFlowExtension() {
    }
}

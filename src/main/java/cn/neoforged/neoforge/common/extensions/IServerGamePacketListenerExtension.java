package cn.neoforged.neoforge.common.extensions;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ServerGamePacketListener;

/**
 * Extension class for {@link ServerGamePacketListener}
 */
public interface IServerGamePacketListenerExtension extends IServerCommonPacketListenerExtension {
    /**
     * {@return the listener this extension is attached to}
     */
    private ServerGamePacketListener self() {
        return (ServerGamePacketListener) this;
    }

    /**
     * NeoForge 兼容层：发送数据包（实现类提供 send）。
     */
    @SuppressWarnings("unchecked")
    private net.minecraft.server.network.ServerCommonPacketListenerImpl selfImpl() {
        return (net.minecraft.server.network.ServerCommonPacketListenerImpl) this;
    }

    /**
     * Sends all given payloads as a bundle to the client.
     *
     * @param payloads the payloads to send
     */
    default void sendBundled(CustomPacketPayload... payloads) {
        this.sendBundled(List.of(payloads));
    }

    /**
     * Sends all given payloads as a bundle to the client.
     *
     * @param payloads the payloads to send
     */
    default void sendBundled(Iterable<CustomPacketPayload> payloads) {
        final List<Packet<? super ClientGamePacketListener>> packets = new ArrayList<>();
        for (CustomPacketPayload payload : payloads) {
            packets.add(new ClientboundCustomPayloadPacket(payload));
        }

        selfImpl().send(new ClientboundBundlePacket(packets));
    }
}

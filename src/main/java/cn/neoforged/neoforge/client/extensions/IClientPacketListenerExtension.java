package cn.neoforged.neoforge.client.extensions;

import net.minecraft.client.multiplayer.ClientPacketListener;
import cn.neoforged.neoforge.attachment.SessionData;

/// Extension interface for [ClientPacketListener].
public interface IClientPacketListenerExtension {
    /// {@return the session attachments of this connection}
    ///
    /// A new [SessionData] is created per connection (to any world / server / lan world).
    ///
    /// @see SessionData
    SessionData getSessionData();
}

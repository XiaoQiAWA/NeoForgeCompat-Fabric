package cn.neoforged.neoforge.common.extensions;

import net.minecraft.server.MinecraftServer;
import cn.neoforged.neoforge.attachment.SessionData;

/// Extension interface for [MinecraftServer].
public interface IMinecraftServerExtension {
    /// {@return the session attachments of this server}
    ///
    /// Available as soon as the server is constructed.
    ///
    /// @see SessionData
    SessionData getSessionData();
}

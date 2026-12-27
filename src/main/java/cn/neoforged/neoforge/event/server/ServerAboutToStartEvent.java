/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package cn.neoforged.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

/**
 * Called before the server loads its levels.  兼容层在 Fabric 的 SERVER_STARTING 回调中先于 {@link ServerStartingEvent} 广播。
 */
public class ServerAboutToStartEvent extends ServerLifecycleEvent {
    public ServerAboutToStartEvent(final MinecraftServer server) {
        super(server);
    }
}

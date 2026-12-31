package cn.neoforged.neoforge.client.internal;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import cn.neoforged.neoforge.client.event.ClientTickEvent;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.common.util.SelfTest;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class SelfTestClient {
    public static void initClient() {
        var clientSelfTestDestination = System.getenv("NEOFORGE_CLIENT_SELFTEST");
        if (clientSelfTestDestination != null) {
            NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre e) -> {
                if (Minecraft.getInstance().gui.overlay() instanceof LoadingOverlay) {
                    return;
                }
                if (Minecraft.getInstance().isRunning()) {
                    SelfTest.writeSelfTestReport(clientSelfTestDestination);
                    Minecraft.getInstance().stop();
                }
            });
        }
    }
}

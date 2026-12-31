package cn.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import cn.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：配置同步任务桩。
 *
 * <p>Fabric 上配置由模组自行同步；原版配置完成信号通过
 * {@code ServerboundFinishConfigurationPacket} 发送，此处仅保留配置任务 API 形状。</p>
 *
 * @param listener 用于标记任务完成的监听器
 */
@ApiStatus.Internal
public record SyncConfig(ServerConfigurationPacketListener listener) implements ICustomConfigurationTask {
    public static final Type TYPE = new Type(NeoForgeMod.MOD_ID + ":sync_config");

    @Override
    public void run(Consumer<CustomPacketPayload> sender) {
        // no-op：配置同步在 Fabric 兼容层不做额外处理
    }

    @Override
    public Type type() {
        return TYPE;
    }
}

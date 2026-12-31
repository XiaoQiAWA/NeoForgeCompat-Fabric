package cn.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：注册表同步任务桩。
 *
 * <p>Fabric 上注册表由原版同步机制处理，此类仅保留配置任务 API 形状。</p>
 */
@ApiStatus.Internal
public record SyncRegistries() implements ICustomConfigurationTask {
    public static final Type TYPE = new Type(NeoForgeMod.MOD_ID + ":sync_registries");

    @Override
    public void run(Consumer<CustomPacketPayload> sender) {
        // no-op：注册表同步由原版机制处理
    }

    @Override
    public Type type() {
        return TYPE;
    }
}

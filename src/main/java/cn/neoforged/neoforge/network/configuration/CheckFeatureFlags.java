package cn.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.common.NeoForgeMod;

/**
 * NeoForge 兼容层：特性标志校验任务桩。
 *
 * <p>Fabric 上双方共享同一原版特性标志集，无需协商。</p>
 */
public record CheckFeatureFlags() implements ICustomConfigurationTask {
  public static final Type TYPE = new Type(NeoForgeMod.MOD_ID + ":check_feature_flags");

  @Override
  public Type type() {
    return TYPE;
  }

  @Override
  public void run(Consumer<CustomPacketPayload> sender) {
    // no-op：特性标志在 Fabric 兼容层不做协商
  }
}

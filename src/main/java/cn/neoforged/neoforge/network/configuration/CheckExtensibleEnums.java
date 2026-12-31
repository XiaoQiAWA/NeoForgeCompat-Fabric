package cn.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import cn.neoforged.neoforge.common.NeoForgeMod;

/**
 * NeoForge 兼容层：可扩展枚举校验任务桩。
 *
 * <p>Fabric 上不做跨端枚举扩展协商，仅保留配置任务 API 形状。</p>
 */
public record CheckExtensibleEnums() implements ICustomConfigurationTask {
  public static final Type TYPE = new Type(NeoForgeMod.MOD_ID + ":check_extensible_enums");

  @Override
  public Type type() {
    return TYPE;
  }

  @Override
  public void run(Consumer<CustomPacketPayload> sender) {
    // no-op：枚举扩展在 Fabric 兼容层不做协商
  }
}

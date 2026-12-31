package cn.neoforged.neoforge.common.data;

import com.mojang.serialization.Codec;
import net.minecraft.data.PackOutput;

import java.util.concurrent.CompletableFuture;

/**
 * NeoForge 兼容层：JSON 编解码器数据提供者。
 */
public abstract class JsonCodecProvider {
  private final PackOutput output;

  protected JsonCodecProvider(PackOutput output) {
    this.output = output;
  }

  /** 生成所有已注册的编解码器 JSON。 */
  public abstract CompletableFuture<Void> run();

  /** 该提供者的名称。 */
  public abstract String getName();
}

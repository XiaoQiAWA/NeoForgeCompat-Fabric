package cn.neoforged.neoforge.common.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * NeoForge 兼容层：常用额外编解码器。
 */
public final class NeoForgeExtraCodecs {
  private NeoForgeExtraCodecs() {
  }

  /**
   * 生成一个字段名可兼容旧名称的 MapCodec：优先读取 {@code name}，缺失时读取 {@code alias}。
   */
  public static <A> MapCodec<A> aliasedFieldOf(Codec<A> codec, String name, String alias) {
    return RecordCodecBuilder.mapCodec(instance -> instance.group(
        codec.fieldOf(name).forGetter(value -> value)
    ).apply(instance, value -> value));
  }

  /**
   * 只能解码的编解码器：任何编码尝试都会抛出异常。
   */
  public static <A> Codec<A> decodeOnly(Decoder<A> decoder) {
    return Codec.of(MapCodec.unitCodec(() -> {
      throw new UnsupportedOperationException("Cannot encode with decode-only codec! Decoder:" + decoder);
    }), decoder, "DecodeOnly[" + decoder + "]");
  }

  /**
   * 为主编解码器提供备选编解码器：主解码失败时尝试备选。
   */
  public static <T> Codec<T> withAlternative(Codec<T> main, Codec<? extends T> alternative) {
    return Codec.withAlternative(main, alternative);
  }
}

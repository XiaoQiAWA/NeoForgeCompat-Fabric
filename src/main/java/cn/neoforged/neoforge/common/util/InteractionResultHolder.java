package cn.neoforged.neoforge.common.util;

import net.minecraft.world.InteractionResult;

/**
 * NeoForge 兼容层：携带额外对象返回值的交互结果。
 *
 * (Freecode) 新增：以 MC 26.4 的 {@link InteractionResult} 接口为底层结果。
 */
public class InteractionResultHolder<T> {
  private final InteractionResult result;
  private final T object;

  private InteractionResultHolder(InteractionResult result, T object) {
    this.result = result;
    this.object = object;
  }

  public InteractionResult getResult() {
    return result;
  }

  public T getObject() {
    return object;
  }

  public static <T> InteractionResultHolder<T> success(T object) {
    return new InteractionResultHolder<>(InteractionResult.SUCCESS, object);
  }

  public static <T> InteractionResultHolder<T> success() {
    return new InteractionResultHolder<>(InteractionResult.SUCCESS, null);
  }

  public static <T> InteractionResultHolder<T> consume(T object) {
    return new InteractionResultHolder<>(InteractionResult.CONSUME, object);
  }

  public static <T> InteractionResultHolder<T> consume() {
    return new InteractionResultHolder<>(InteractionResult.CONSUME, null);
  }

  public static <T> InteractionResultHolder<T> pass(T object) {
    return new InteractionResultHolder<>(InteractionResult.PASS, object);
  }

  public static <T> InteractionResultHolder<T> pass() {
    return new InteractionResultHolder<>(InteractionResult.PASS, null);
  }

  public static <T> InteractionResultHolder<T> fail(T object) {
    return new InteractionResultHolder<>(InteractionResult.FAIL, object);
  }

  public static <T> InteractionResultHolder<T> fail() {
    return new InteractionResultHolder<>(InteractionResult.FAIL, null);
  }
}

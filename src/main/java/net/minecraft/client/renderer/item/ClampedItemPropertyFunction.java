package net.minecraft.client.renderer.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * (Freecode) 旧版会自动把返回值钳制在 [0, 1] 的谓词接口。
 */
public interface ClampedItemPropertyFunction extends ItemPropertyFunction {
  @Override
  default float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
    float value = this.unclampedCall(stack, level, entity, seed);
    return Math.max(0.0F, Math.min(1.0F, value));
  }

  float unclampedCall(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);
}

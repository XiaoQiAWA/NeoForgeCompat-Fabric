package net.minecraft.client.renderer.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * (Freecode) 26.4 移除了旧的物品模型谓词接口，这里保留旧签名供兼容层与旧版模组使用。
 */
@FunctionalInterface
public interface ItemPropertyFunction {
  float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);
}

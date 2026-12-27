package cn.neoforged.neoforge.client.color.item;

import net.minecraft.world.item.ItemStack;

/**
 * 26.4 移除了原版 {@code ItemColor} 与 {@code ItemColors}，物品染色改为数据驱动的
 * {@code ItemTintSource}。这里保留旧式接口，供兼容旧版 Zeta/模组注册物品染色使用。
 */
@FunctionalInterface
public interface ItemColor {
  /**
   * @param stack     正在渲染的物品堆
   * @param tintIndex 模型面片上的染色层索引（0 起）
   * @return ARGB 颜色；-1 表示不着色
   */
  int getColor(ItemStack stack, int tintIndex);
}

package cn.neoforged.neoforge.client.color.item;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/**
 * 兼容旧版 {@code ItemColors} 的物品染色注册表。
 *
 * <p>注册的物品颜色由 {@code CuboidItemModelWrapperMixin} 在物品模型生成渲染状态时应用，
 * 按模型面片的 {@code tintIndex} 调用对应的 {@link ItemColor}。</p>
 */
public final class ItemColors {
  private final Map<Item, ItemColor> itemColors = new IdentityHashMap<>();

  public void register(ItemColor color, ItemLike... items) {
    for (ItemLike item : items) {
      this.itemColors.put(item.asItem(), color);
    }
  }

  public @Nullable ItemColor getItemColor(ItemLike item) {
    return this.itemColors.get(item.asItem());
  }

  public boolean hasColor(Item item) {
    return this.itemColors.containsKey(item);
  }

  public int getColor(ItemStack stack, int tintIndex) {
    ItemColor color = this.itemColors.get(stack.getItem());
    return color == null ? -1 : color.getColor(stack, tintIndex);
  }
}

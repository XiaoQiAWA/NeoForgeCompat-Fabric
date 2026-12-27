package cn.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/**  NeoForge 兼容层：物品处理器辅助方法。 */
public final class ItemHandlerHelper {
  private ItemHandlerHelper() {
  }

  public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
    if (dest == null || stack.isEmpty()) {
      return stack;
    }
    for (int i = 0; i < dest.getSlots(); i++) {
      stack = dest.insertItem(i, stack, simulate);
      if (stack.isEmpty()) {
        return ItemStack.EMPTY;
      }
    }
    return stack;
  }

  public static ItemStack insertItemStacked(IItemHandler dest, ItemStack stack, boolean simulate) {
    return insertItem(dest, stack, simulate);
  }

  public static boolean canItemStacksStack(ItemStack a, ItemStack b) {
    return !a.isEmpty() && ItemStack.isSameItemSameComponents(a, b);
  }
}

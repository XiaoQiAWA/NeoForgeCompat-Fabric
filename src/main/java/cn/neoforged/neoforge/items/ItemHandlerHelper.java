package cn.neoforged.neoforge.items;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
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

  // (Freecode) 26.4: 真实实现——优先放入指定槽位，其次放入背包，装不下的部分掉落到地上
  public static void giveItemToPlayer(Player player, ItemStack stack, int favoredSlot) {
    if (stack.isEmpty() || player.level().isClientSide()) {
      return;
    }
    ItemStack remaining = stack.copy();
    Inventory inventory = player.getInventory();
    if (favoredSlot >= 0 && favoredSlot < inventory.getContainerSize()
        && inventory.getItem(favoredSlot).isEmpty()) {
      inventory.setItem(favoredSlot, remaining);
      remaining = ItemStack.EMPTY;
    } else {
      inventory.add(remaining);
    }
    if (!remaining.isEmpty()) {
      player.drop(remaining, false, net.minecraft.util.Prediction.SERVER_ONLY);
    }
  }
}

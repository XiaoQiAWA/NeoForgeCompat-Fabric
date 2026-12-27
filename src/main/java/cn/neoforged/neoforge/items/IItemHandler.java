package cn.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/**  NeoForge 兼容层：物品槽处理器接口（对应 1.21 之前的 IItemHandler）。 */
public interface IItemHandler {
  int getSlots();

  ItemStack getStackInSlot(int slot);

  ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

  ItemStack extractItem(int slot, int amount, boolean simulate);

  int getSlotLimit(int slot);

  boolean isItemValid(int slot, ItemStack stack);
}

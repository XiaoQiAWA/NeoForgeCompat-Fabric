package cn.neoforged.neoforge.items.wrapper;

import cn.neoforged.neoforge.items.IItemHandlerModifiable;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/**  NeoForge 兼容层：把原版 {@link Container} 包装为 {@link IItemHandler}。 */
public class InvWrapper implements IItemHandlerModifiable {
  private final Container inv;

  public InvWrapper(Container inv) {
    this.inv = inv;
  }

  public Container getInv() {
    return this.inv;
  }

  @Override
  public void setStackInSlot(int slot, ItemStack stack) {
    if (slot < 0 || slot >= this.inv.getContainerSize()) {
      return;
    }
    this.inv.setItem(slot, stack);
    this.inv.setChanged();
  }

  @Override
  public int getSlots() {
    return inv.getContainerSize();
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    return inv.getItem(slot);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (stack.isEmpty()) {
      return ItemStack.EMPTY;
    }
    if (!inv.canPlaceItem(slot, stack)) {
      return stack;
    }
    ItemStack existing = inv.getItem(slot);
    int limit = Math.min(inv.getMaxStackSize(), stack.getMaxStackSize());
    if (!existing.isEmpty()) {
      if (!ItemStack.isSameItemSameComponents(existing, stack)) {
        return stack;
      }
      limit -= existing.getCount();
    }
    if (limit <= 0) {
      return stack;
    }
    int moved = Math.min(limit, stack.getCount());
    if (!simulate) {
      if (existing.isEmpty()) {
        inv.setItem(slot, stack.copyWithCount(moved));
      } else {
        existing.grow(moved);
      }
      inv.setChanged();
    }
    ItemStack remainder = stack.copy();
    remainder.shrink(moved);
    return remainder;
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    if (amount <= 0) {
      return ItemStack.EMPTY;
    }
    ItemStack existing = inv.getItem(slot);
    if (existing.isEmpty()) {
      return ItemStack.EMPTY;
    }
    int taken = Math.min(amount, existing.getCount());
    ItemStack result = existing.copyWithCount(taken);
    if (!simulate) {
      existing.shrink(taken);
      if (existing.isEmpty()) {
        inv.setItem(slot, ItemStack.EMPTY);
      }
      inv.setChanged();
    }
    return result;
  }

  @Override
  public int getSlotLimit(int slot) {
    return inv.getMaxStackSize();
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return inv.canPlaceItem(slot, stack);
  }
}

package cn.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/**  NeoForge 兼容层：基于物品栈数组的处理器。 */
public class ItemStackHandler implements IItemHandlerModifiable {
  private final ItemStack[] stacks;
  private final int slotLimit;

  public ItemStackHandler() {
    this(1);
  }

  public ItemStackHandler(int size) {
    this(size, 64);
  }

  public ItemStackHandler(int size, int slotLimit) {
    this.stacks = new ItemStack[size];
    java.util.Arrays.fill(this.stacks, ItemStack.EMPTY);
    this.slotLimit = slotLimit;
  }

  protected void onContentsChanged(int slot) {
  }

  @Override
  public int getSlots() {
    return stacks.length;
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    return stacks[slot];
  }

  @Override
  public void setStackInSlot(int slot, ItemStack stack) {
    this.stacks[slot] = stack;
    onContentsChanged(slot);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (stack.isEmpty() || !isItemValid(slot, stack)) {
      return stack;
    }
    ItemStack existing = stacks[slot];
    int limit = Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
      return stack;
    }
    int room = limit - existing.getCount();
    if (room <= 0) {
      return stack;
    }
    int moved = Math.min(room, stack.getCount());
    if (!simulate) {
      if (existing.isEmpty()) {
        stacks[slot] = stack.copyWithCount(moved);
      } else {
        existing.grow(moved);
      }
      onContentsChanged(slot);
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
    ItemStack existing = stacks[slot];
    if (existing.isEmpty()) {
      return ItemStack.EMPTY;
    }
    int taken = Math.min(amount, existing.getCount());
    ItemStack result = existing.copyWithCount(taken);
    if (!simulate) {
      existing.shrink(taken);
      if (existing.isEmpty()) {
        stacks[slot] = ItemStack.EMPTY;
      }
      onContentsChanged(slot);
    }
    return result;
  }

  @Override
  public int getSlotLimit(int slot) {
    return slotLimit;
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return true;
  }
}

package cn.neoforged.neoforge.items.wrapper;

import cn.neoforged.neoforge.items.IItemHandler;
import net.minecraft.core.Direction;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**  NeoForge 兼容层：带朝向过滤的原版容器包装。 */
public class SidedInvWrapper extends InvWrapper {
  private final WorldlyContainer inv;
  private final @Nullable Direction side;

  public SidedInvWrapper(WorldlyContainer inv, @Nullable Direction side) {
    super(inv);
    this.inv = inv;
    this.side = side;
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    return super.isItemValid(slot, stack);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (!isInputSlot(slot)) {
      return stack;
    }
    return super.insertItem(slot, stack, simulate);
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    if (!isOutputSlot(slot)) {
      return ItemStack.EMPTY;
    }
    return super.extractItem(slot, amount, simulate);
  }

  private boolean isInputSlot(int slot) {
    if (side == null) {
      return true;
    }
    for (int available : inv.getSlotsForFace(side)) {
      if (available == slot) {
        return true;
      }
    }
    return false;
  }

  private boolean isOutputSlot(int slot) {
    return isInputSlot(slot);
  }
}

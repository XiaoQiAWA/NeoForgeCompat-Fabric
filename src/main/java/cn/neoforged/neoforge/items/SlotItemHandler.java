package cn.neoforged.neoforge.items;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge 兼容层：把 {@link IItemHandler} 的一个槽位包装为原版 {@link Slot}。
 * 真实读写都委托给背后的处理器，容器仅作为槽位载体。
 */
public class SlotItemHandler extends Slot {
  private final IItemHandler itemHandler;
  private final int handlerIndex;

  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
    this(itemHandler, index, xPosition, yPosition, Slot.Section.CONTAINER);
  }

  public SlotItemHandler(IItemHandler itemHandler, int index, int xPosition, int yPosition, Slot.Section section) {
    super(new HandlerContainer(itemHandler), index, xPosition, yPosition, section);
    this.itemHandler = itemHandler;
    this.handlerIndex = index;
  }

  public IItemHandler getItemHandler() {
    return this.itemHandler;
  }

  @Override
  public boolean mayPlace(ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    return this.itemHandler.isItemValid(this.handlerIndex, stack);
  }

  @Override
  public ItemStack getItem() {
    return this.itemHandler.getStackInSlot(this.handlerIndex);
  }

  @Override
  public boolean hasItem() {
    return !this.getItem().isEmpty();
  }

  @Override
  public void setByPlayer(ItemStack stack) {
    this.setByPlayer(stack, this.getItem());
  }

  @Override
  public void setByPlayer(ItemStack stack, ItemStack previous) {
    this.set(stack);
  }

  @Override
  public void set(ItemStack stack) {
    if (this.itemHandler instanceof IItemHandlerModifiable modifiable) {
      modifiable.setStackInSlot(this.handlerIndex, stack);
    }
  }

  @Override
  public void setChanged() {
  }

  @Override
  public int getMaxStackSize() {
    return this.itemHandler.getSlotLimit(this.handlerIndex);
  }

  @Override
  public int getMaxStackSize(ItemStack stack) {
    return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
  }

  @Override
  public ItemStack remove(int amount) {
    return this.itemHandler.extractItem(this.handlerIndex, amount, false);
  }

  @Override
  public boolean mayPickup(Player player) {
    return !this.getItem().isEmpty();
  }

  /** 槽位背后的只读容器视图，保证 {@code slot.container} 的读取行为一致。 */
  private static final class HandlerContainer implements Container {
    private final IItemHandler handler;

    private HandlerContainer(IItemHandler handler) {
      this.handler = handler;
    }

    @Override
    public int getContainerSize() {
      return this.handler.getSlots();
    }

    @Override
    public boolean isEmpty() {
      for (int i = 0; i < this.handler.getSlots(); i++) {
        if (!this.handler.getStackInSlot(i).isEmpty()) {
          return false;
        }
      }
      return true;
    }

    @Override
    public ItemStack getItem(int slot) {
      return this.handler.getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
      return this.handler.extractItem(slot, count, false);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
      return this.handler.extractItem(slot, this.handler.getStackInSlot(slot).getCount(), false);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
      if (this.handler instanceof IItemHandlerModifiable modifiable) {
        modifiable.setStackInSlot(slot, stack);
      }
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
      return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
      return this.handler.isItemValid(slot, stack);
    }

    @Override
    public void clearContent() {
      if (this.handler instanceof IItemHandlerModifiable modifiable) {
        for (int i = 0; i < this.handler.getSlots(); i++) {
          modifiable.setStackInSlot(i, ItemStack.EMPTY);
        }
      }
    }
  }
}

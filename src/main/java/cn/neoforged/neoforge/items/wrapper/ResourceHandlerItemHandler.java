package cn.neoforged.neoforge.items.wrapper;

import cn.neoforged.neoforge.items.IItemHandler;
import cn.neoforged.neoforge.transfer.ResourceHandler;
import cn.neoforged.neoforge.transfer.item.ItemResource;
import cn.neoforged.neoforge.transfer.transaction.Transaction;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge 兼容层：把新版 {@link ResourceHandler}&lt;{@link ItemResource}&gt; 适配为旧式 {@link IItemHandler}。
 * 每次插入/取出都在独立事务中进行，模拟操作不提交事务。
 */
public class ResourceHandlerItemHandler implements IItemHandler {
  private final ResourceHandler<ItemResource> handler;

  public ResourceHandlerItemHandler(ResourceHandler<ItemResource> handler) {
    this.handler = handler;
  }

  public ResourceHandler<ItemResource> getHandler() {
    return this.handler;
  }

  @Override
  public int getSlots() {
    return this.handler.size();
  }

  @Override
  public ItemStack getStackInSlot(int slot) {
    if (slot < 0 || slot >= this.handler.size()) {
      return ItemStack.EMPTY;
    }
    ItemResource resource = this.handler.getResource(slot);
    int amount = this.handler.getAmountAsInt(slot);
    if (resource.isEmpty() || amount <= 0) {
      return ItemStack.EMPTY;
    }
    return resource.toStack(amount);
  }

  @Override
  public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
    if (stack.isEmpty() || slot < 0 || slot >= this.handler.size()) {
      return stack;
    }
    ItemResource resource = ItemResource.of(stack);
    int amount = stack.getCount();
    try (Transaction transaction = Transaction.open(null)) {
      int inserted = this.handler.insert(slot, resource, amount, transaction);
      if (!simulate) {
        transaction.commit();
      }
      return stack.copyWithCount(amount - inserted);
    }
  }

  @Override
  public ItemStack extractItem(int slot, int amount, boolean simulate) {
    if (amount <= 0 || slot < 0 || slot >= this.handler.size()) {
      return ItemStack.EMPTY;
    }
    ItemResource resource = this.handler.getResource(slot);
    int available = this.handler.getAmountAsInt(slot);
    if (resource.isEmpty() || available <= 0) {
      return ItemStack.EMPTY;
    }
    int request = Math.min(amount, available);
    try (Transaction transaction = Transaction.open(null)) {
      int extracted = this.handler.extract(slot, resource, request, transaction);
      if (!simulate) {
        transaction.commit();
      }
      return extracted <= 0 ? ItemStack.EMPTY : resource.toStack(extracted);
    }
  }

  @Override
  public int getSlotLimit(int slot) {
    if (slot < 0 || slot >= this.handler.size()) {
      return 0;
    }
    return this.handler.getCapacityAsInt(slot, ItemResource.EMPTY);
  }

  @Override
  public boolean isItemValid(int slot, ItemStack stack) {
    if (stack.isEmpty() || slot < 0 || slot >= this.handler.size()) {
      return false;
    }
    return this.handler.isValid(slot, ItemResource.of(stack));
  }
}

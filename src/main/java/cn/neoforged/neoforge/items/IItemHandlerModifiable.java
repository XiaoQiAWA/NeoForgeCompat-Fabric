package cn.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/** NeoForge 兼容层：可写的物品槽处理器接口。 */
public interface IItemHandlerModifiable extends IItemHandler {
  void setStackInSlot(int slot, ItemStack stack);
}

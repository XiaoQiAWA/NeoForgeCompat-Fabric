package cn.neoforged.neoforge.event.furnace;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import cn.neoforged.bus.api.Event;
import org.jspecify.annotations.Nullable;

/**  NeoForge 兼容层：熔炉燃料燃烧时间事件。 */
public class FurnaceFuelBurnTimeEvent extends Event {
  private final ItemStack itemStack;
  private final @Nullable RecipeType<?> recipeType;
  private int burnTime;

  public FurnaceFuelBurnTimeEvent(ItemStack itemStack) {
    this(itemStack, 0, null);
  }

  public FurnaceFuelBurnTimeEvent(ItemStack itemStack, int burnTime) {
    this(itemStack, burnTime, null);
  }

  public FurnaceFuelBurnTimeEvent(ItemStack itemStack, int burnTime, @Nullable RecipeType<?> recipeType) {
    this.itemStack = itemStack;
    this.burnTime = burnTime;
    this.recipeType = recipeType;
  }

  public ItemStack getItemStack() {
    return itemStack;
  }

  public @Nullable RecipeType<?> getRecipeType() {
    return recipeType;
  }

  public int getBurnTime() {
    return burnTime;
  }

  public void setBurnTime(int burnTime) {
    this.burnTime = burnTime;
  }
}

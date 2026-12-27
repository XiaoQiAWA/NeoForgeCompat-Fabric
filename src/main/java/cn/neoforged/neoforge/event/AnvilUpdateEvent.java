package cn.neoforged.neoforge.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：铁砧结果计算事件。 */
public class AnvilUpdateEvent extends Event implements ICancellableEvent {
  private final ItemStack left;
  private final ItemStack right;
  @Nullable
  private final String name;
  private final VanillaResult vanillaResult;
  private final Player player;

  private ItemStack output;
  private int xpCost;
  private int materialCost;

  public AnvilUpdateEvent(ItemStack left, ItemStack right, @Nullable String name, ItemStack result, int xpCost, int materialCost, Player player) {
    this.left = left;
    this.right = right;
    this.name = name;
    this.vanillaResult = new VanillaResult(result, xpCost, materialCost);
    this.player = player;
    this.output = result.copy();
    this.xpCost = xpCost;
    this.materialCost = materialCost;
  }

  public ItemStack getLeft() {
    return this.left.copy();
  }

  public ItemStack getRight() {
    return this.right.copy();
  }

  @Nullable
  public String getName() {
    return name;
  }

  public VanillaResult getVanillaResult() {
    return vanillaResult;
  }

  public ItemStack getOutput() {
    return output;
  }

  public void setOutput(ItemStack output) {
    this.output = output;
  }

  public int getXpCost() {
    return this.xpCost;
  }

  public void setXpCost(int xpCost) {
    this.xpCost = xpCost;
  }

  /**  旧版 Forge/Zeta 使用的别名，等价于 {@link #setXpCost(int)}。 */
  public void setCost(int cost) {
    this.setXpCost(cost);
  }

  /**  旧版 Forge/Zeta 使用的别名，等价于 {@link #getXpCost()}。 */
  public int getCost() {
    return this.getXpCost();
  }

  public int getMaterialCost() {
    return materialCost;
  }

  public void setMaterialCost(int materialCost) {
    this.materialCost = materialCost;
  }

  public Player getPlayer() {
    return this.player;
  }

  @Override
  public void setCanceled(boolean canceled) {
    ICancellableEvent.super.setCanceled(canceled);
  }

  public record VanillaResult(ItemStack output, int xpCost, int materialCost) {
    public ItemStack output() {
      return this.output.copy();
    }
  }
}

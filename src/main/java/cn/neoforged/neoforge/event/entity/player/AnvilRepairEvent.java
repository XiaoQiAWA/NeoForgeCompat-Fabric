package cn.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 *  NeoForge 兼容层：从旧版本保留的铁砧取走结果事件。
 *
 * <p>NeoForge 26.4 已用 {@code AnvilCraftEvent} 取代该事件，Zeta 的 wrapper 仍需要它。</p>
 */
public class AnvilRepairEvent extends PlayerEvent {
  private final ItemStack left;
  private final ItemStack right;
  private final ItemStack output;
  private float breakChance;

  public AnvilRepairEvent(Player player, ItemStack left, ItemStack right, ItemStack output) {
    super(player);
    this.left = left;
    this.right = right;
    this.output = output;
    this.breakChance = 0.12F;
  }

  public ItemStack getOutput() {
    return output;
  }

  public ItemStack getLeft() {
    return left;
  }

  public ItemStack getRight() {
    return right;
  }

  public float getBreakChance() {
    return breakChance;
  }

  public void setBreakChance(float breakChance) {
    this.breakChance = breakChance;
  }
}

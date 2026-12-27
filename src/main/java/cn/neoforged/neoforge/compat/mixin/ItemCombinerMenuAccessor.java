package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ResultContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**  通过访问器读取 {@link ItemCombinerMenu} 的受保护字段。 */
@Mixin(ItemCombinerMenu.class)
public interface ItemCombinerMenuAccessor {
  @Accessor("inputSlots")
  Container neocompat$getInputSlots();

  @Accessor("resultSlots")
  ResultContainer neocompat$getResultSlots();

  @Accessor("player")
  Player neocompat$getPlayer();
}

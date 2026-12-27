package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/**  熔炉计算燃料燃烧时间时广播 {@code FurnaceFuelBurnTimeEvent}。 */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
  @WrapMethod(method = "getBurnDuration")
  private int neocompat$burnDuration(ServerLevel level, ItemStack fuelItem, Operation<Integer> original) {
    int vanilla = original.call(level, fuelItem);
    FurnaceFuelBurnTimeEvent event = new FurnaceFuelBurnTimeEvent(fuelItem, vanilla, null);
    NeoForge.EVENT_BUS.post(event);
    return event.getBurnTime();
  }
}

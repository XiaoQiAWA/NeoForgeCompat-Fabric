package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.dispenser.LegacyDispenseRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** (Freecode) 让通过 LegacyDispenseRegistry 登记的旧式发射行为优先于数据驱动列表执行。 */
@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {
	@Inject(
		method = "getDispenseMethods(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
		at = @At("RETURN"),
		cancellable = true
	)
	private void neoforgecompat$prependLegacy(ServerLevel level, ItemStack stack, CallbackInfoReturnable<List<DispenseBehavior>> cir) {
		DispenseBehavior legacy = LegacyDispenseRegistry.get(stack.getItem());
		if (legacy != null) {
			List<DispenseBehavior> original = cir.getReturnValue();
			List<DispenseBehavior> combined = new ArrayList<>(original.size() + 1);
			combined.add(legacy);
			combined.addAll(original);
			cir.setReturnValue(combined);
		}
	}
}

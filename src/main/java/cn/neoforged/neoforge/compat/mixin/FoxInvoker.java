package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**  访问 {@code Fox#addTrustedEntity(LivingEntity)} 的私有方法。 */
@Mixin(Fox.class)
public interface FoxInvoker {
  @Invoker("addTrustedEntity")
  void neocompat$addTrustedEntity(LivingEntity entity);
}

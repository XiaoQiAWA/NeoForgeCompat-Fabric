package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.HolderGetter;
import net.minecraft.resources.RegistryOps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 兼容层：读取 RegistryOps 私有 getterProvider，供 LootTableLoadEvent.getRegistries() 使用。 */
@Mixin(RegistryOps.class)
public interface RegistryOpsAccessor {
  @Accessor("getterProvider")
  HolderGetter.Provider neocompat$getGetterProvider();
}

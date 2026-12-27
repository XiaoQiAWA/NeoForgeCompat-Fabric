package cn.neoforged.neoforge.compat.mixin;

import java.util.EnumSet;
import java.util.Set;

import cn.neoforged.neoforge.compat.CompatSpawnSettingsBridge;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 *  兼容层：暴露 Fabric {@code SpawnSettingsContextImpl} 已声明的生成分类集合。
 */
@Mixin(targets = "net.fabricmc.fabric.impl.biome.modification.BiomeModificationContextImpl$SpawnSettingsContextImpl")
public abstract class FabricSpawnSettingsContextMixin implements CompatSpawnSettingsBridge {
  @Shadow
  @Final
  private EnumSet<MobCategory> definedCategories;

  @Override
  public Set<MobCategory> neocompat$getDefinedCategories() {
    return this.definedCategories.isEmpty()
        ? EnumSet.noneOf(MobCategory.class)
        : EnumSet.copyOf(this.definedCategories);
  }
}

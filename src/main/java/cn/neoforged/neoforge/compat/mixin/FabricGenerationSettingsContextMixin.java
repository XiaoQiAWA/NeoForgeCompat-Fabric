package cn.neoforged.neoforge.compat.mixin;

import java.util.List;

import cn.neoforged.neoforge.compat.CompatGenerationSettingsBridge;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 *  兼容层：暴露 Fabric {@code GenerationSettingsContextImpl} 内部的生成设置与重建标记。
 */
@Mixin(targets = "net.fabricmc.fabric.impl.biome.modification.BiomeModificationContextImpl$GenerationSettingsContextImpl")
public abstract class FabricGenerationSettingsContextMixin implements CompatGenerationSettingsBridge {
  @Shadow
  @Final
  private BiomeGenerationSettings generationSettings;

  @Shadow
  boolean rebuildFeatures;

  @Override
  public void neocompat$setCarvers(HolderSet<WorldCarver> carvers) {
    this.generationSettings.carvers = carvers;
  }

  @Override
  public void neocompat$setFeatures(List<HolderSet<PlacedFeature>> features) {
    this.generationSettings.features = features;
  }

  @Override
  public void neocompat$markFeaturesChanged() {
    this.rebuildFeatures = true;
  }
}

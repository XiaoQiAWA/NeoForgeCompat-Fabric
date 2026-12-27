package cn.neoforged.neoforge.common.world;

import java.util.Optional;

import net.minecraft.world.level.biome.BiomeSpecialEffects;

/**
 *  NeoForge 兼容层：生物群系视觉效果构建器，提供读取与清除覆盖值的能力。
 */
public class BiomeSpecialEffectsBuilder extends BiomeSpecialEffects.Builder {
  public static BiomeSpecialEffectsBuilder copyOf(BiomeSpecialEffects baseEffects) {
    BiomeSpecialEffectsBuilder builder = BiomeSpecialEffectsBuilder.create(baseEffects.waterColor());
    builder.grassColorModifier = baseEffects.grassColorModifier();
    baseEffects.foliageColorOverride().ifPresent(builder::foliageColorOverride);
    baseEffects.dryFoliageColorOverride().ifPresent(builder::dryFoliageColorOverride);
    baseEffects.grassColorOverride().ifPresent(builder::grassColorOverride);
    return builder;
  }

  public static BiomeSpecialEffectsBuilder create(int waterColor) {
    return new BiomeSpecialEffectsBuilder(waterColor);
  }

  protected BiomeSpecialEffectsBuilder(int waterColor) {
    super();
    this.waterColor(waterColor);
  }

  public BiomeSpecialEffectsBuilder foliageColorOverride(Optional<Integer> foliageColor) {
    this.foliageColorOverride = foliageColor;
    return this;
  }

  public BiomeSpecialEffectsBuilder dryFoliageColorOverride(Optional<Integer> dryFoliageColor) {
    this.dryFoliageColorOverride = dryFoliageColor;
    return this;
  }

  public BiomeSpecialEffectsBuilder grassColorOverride(Optional<Integer> grassColor) {
    this.grassColorOverride = grassColor;
    return this;
  }

  public int waterColor() {
    return this.waterColor.getAsInt();
  }

  public BiomeSpecialEffects.GrassColorModifier getGrassColorModifier() {
    return this.grassColorModifier;
  }

  public Optional<Integer> getFoliageColorOverride() {
    return this.foliageColorOverride;
  }

  public Optional<Integer> getDryFoliageColorOverride() {
    return this.dryFoliageColorOverride;
  }

  public Optional<Integer> getGrassColorOverride() {
    return this.grassColorOverride;
  }
}

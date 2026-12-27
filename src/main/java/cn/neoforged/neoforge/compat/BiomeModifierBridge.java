package cn.neoforged.neoforge.compat;

import java.util.List;

import cn.neoforged.neoforge.common.world.BiomeModifier;
import cn.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import cn.neoforged.neoforge.registries.NeoForgeRegistries;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;

/**
 *  兼容层：把 NeoForge 数据包生物群系修改器接入 Fabric 的生物群系修改流程。
 */
public final class BiomeModifierBridge {
  private static final Identifier ID = Identifier.fromNamespaceAndPath("neoforge", "biome_modifiers");

  private BiomeModifierBridge() {
  }

  public static void register() {
    BiomeModifications.create(ID).add(
        ModificationPhase.POST_PROCESSING,
        selection -> hasModifiers(selection.getRegistryAccess()),
        BiomeModifierBridge::apply);
  }

  private static boolean hasModifiers(RegistryAccess access) {
    return access.lookup(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
        .map(registry -> !registry.entrySet().isEmpty())
        .orElse(false);
  }

  private static void apply(BiomeSelectionContext selection, BiomeModificationContext context) {
    RegistryAccess access = selection.getRegistryAccess();
    List<BiomeModifier> modifiers = access.lookup(NeoForgeRegistries.Keys.BIOME_MODIFIERS)
        .map(registry -> registry.listElements().map(Holder::value).toList())
        .orElse(List.of());
    if (modifiers.isEmpty()) {
      return;
    }

    ModifiableBiomeInfo.BiomeInfo.Builder builder =
        ModifiableBiomeInfo.BiomeInfo.Builder.wrap(context, selection.getBiomeHolder());
    for (BiomeModifier.Phase phase : BiomeModifier.Phase.values()) {
      for (BiomeModifier modifier : modifiers) {
        modifier.modify(access, selection.getBiomeHolder(), phase, builder);
      }
    }
    builder.applyToFabric();
  }
}

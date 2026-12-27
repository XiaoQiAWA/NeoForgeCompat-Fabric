package cn.neoforged.neoforge.compat.mixin.client;

import cn.neoforged.neoforge.client.color.item.ItemColors;
import cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import cn.neoforged.neoforge.compat.ClientColorHandlersCompat;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 兼容层：在 26.4 的物品模型生成渲染状态后应用旧式 {@code ItemColors} 与特殊模型渲染器。
 *
 * <p>颜色部分遍历模型面片求出最大 {@code tintIndex}，按层调用 {@code ItemColor.getColor(stack, layer)}
 * 覆写 {@code tintLayers}，从而让旧版通过物品染色接口注册的着色继续生效。</p>
 *
 * <p>特殊渲染器部分读取 {@link IClientItemExtensions#getSpecialModelRenderer(ItemStack)}，
 * 通过 {@code setupSpecialModel} 挂到渲染层上，替代 26.4 已移除的旧版 BEWLR。</p>
 */
@Mixin(CuboidItemModelWrapper.class)
public abstract class CuboidItemModelWrapperMixin {
  @Shadow
  private ItemQuads itemQuads;

  @Inject(method = "update", at = @At("RETURN"))
  private void neocompat$applyLegacyItemColors(ItemStackRenderState output, ItemStack item,
                                               ItemModelResolver resolver, ItemDisplayContext displayContext,
                                               @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed,
                                               CallbackInfo ci,
                                               @Local ItemStackRenderState.LayerRenderState layer) {
    ItemColors colors = ClientColorHandlersCompat.getItemColors();
    if (colors.hasColor(item.getItem())) {
      int maxTint = -1;
      for (BakedQuad quad : this.itemQuads.all()) {
        int tintIndex = quad.materialInfo().tintIndex();
        if (tintIndex > maxTint) {
          maxTint = tintIndex;
        }
      }
      if (maxTint >= 0) {
        IntList tintLayers = layer.tintLayers();
        tintLayers.clear();
        for (int i = 0; i <= maxTint; i++) {
          int tint = colors.getColor(item, i);
          tintLayers.add(tint);
          output.appendModelIdentityElement(tint);
        }
      }
    }

    SpecialModelRenderer<?> specialRenderer = IClientItemExtensions.of(item).getSpecialModelRenderer(item);
    if (specialRenderer != null) {
      neocompat$applySpecialRenderer(layer, specialRenderer, item);
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static void neocompat$applySpecialRenderer(ItemStackRenderState.LayerRenderState layer,
                                                      SpecialModelRenderer renderer, ItemStack item) {
    SpecialModelRenderer<Object> typed = (SpecialModelRenderer<Object>) renderer;
    layer.setupSpecialModel(typed, typed.extractArgument(item));
    List<Vector3fc> extents = new ArrayList<>();
    typed.getExtents(extents::add);
    if (!extents.isEmpty()) {
      Vector3fc[] array = extents.toArray(Vector3fc[]::new);
      layer.setExtents(() -> array);
    }
  }
}

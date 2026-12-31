package cn.neoforged.neoforge.client.model.generators.template;

import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import cn.neoforged.neoforge.client.model.ExtraFaceData;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * NeoForge 兼容层：扩展模型模板。
 *
 * <p>在原版 ModelTemplate 基础上增加变换、元素、根变换等附加属性，
 * 供 {@link ExtendedModelTemplateBuilder} 构建。</p>
 */
public class ExtendedModelTemplate extends ModelTemplate {
  final Map<ItemDisplayContext, TransformVecBuilder> transforms = new LinkedHashMap<>();
  final java.util.List<ElementBuilder> elements = new java.util.ArrayList<>();
  @Nullable
  CustomLoaderBuilder customLoader;
  final RootTransformsBuilder rootTransforms = new RootTransformsBuilder();
  final Map<String, Boolean> partVisibilities = new HashMap<>();
  @Nullable
  Boolean ambientOcclusion;
  UnbakedModel.@Nullable GuiLight guiLight;
  final Map<String, ExtraFaceData> itemLayerFaceData = new HashMap<>();

  public ExtendedModelTemplate(Optional<Identifier> model, Optional<String> suffix, TextureSlot... requiredSlots) {
    super(model, suffix, requiredSlots);
  }
}

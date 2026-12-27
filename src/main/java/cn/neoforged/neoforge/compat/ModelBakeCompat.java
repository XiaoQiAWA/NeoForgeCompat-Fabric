package cn.neoforged.neoforge.compat;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import cn.neoforged.neoforge.client.event.ModelEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.jetbrains.annotations.Nullable;

/**  模型烘焙事件的桥接辅助：记录当前烘焙的 ModelBakery 供 BakingCompleted 使用。 */
public final class ModelBakeCompat {
  private static volatile @Nullable ModelBakery lastBakery;

  private ModelBakeCompat() {
  }

  public static void setLastBakery(ModelBakery bakery) {
    lastBakery = bakery;
  }

  /** 广播 ModelEvent.ModifyBakingResult。 */
  public static void onModifyBakingResult(ModelBakery.BakingResult result, ModelBakery bakery,
      net.minecraft.client.resources.model.sprite.MaterialBaker materialBaker,
      net.minecraft.client.renderer.texture.SpriteLoader.Preparations blockAtlas,
      net.minecraft.client.renderer.texture.SpriteLoader.Preparations itemAtlas) {
    lastBakery = bakery;
    NeoForgeRegistrationBridge.post(new ModelEvent.ModifyBakingResult(result, materialBaker, blockAtlas, itemAtlas, bakery));
  }

  /** 广播 ModelEvent.BakingCompleted。 */
  public static void onBakingCompleted(ModelManager manager, ModelBakery.BakingResult result) {
    ModelBakery bakery = lastBakery;
    if (bakery != null) {
      NeoForgeRegistrationBridge.post(new ModelEvent.BakingCompleted(manager, result, bakery));
    }
  }
}

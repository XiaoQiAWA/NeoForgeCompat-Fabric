package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import cn.neoforged.neoforge.compat.ModelBakeCompat;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.BiFunction;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.compat.StandaloneModelCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/** 兼容层：模型依赖发现阶段广播 {@code ModelEvent.RegisterStandalone} 并加入独立模型依赖。 */
@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
  @Inject(
    method = "discoverModelDependencies",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelDiscovery;resolve()Ljava/util/Map;"))
  private static void neocompat$addStandaloneModels(Map<Identifier, UnbakedModel> allModels,
                                                    BlockStateModelLoader.LoadedModels blockStateModels,
                                                    ClientItemInfoLoader.LoadedClientInfos itemInfos,
                                                    CallbackInfoReturnable<?> cir,
                                                    @Local ModelDiscovery result) {
    StandaloneModelCompat.collectAndAddRoots(result);
  }

  /**  在烘焙结果合并前广播 ModelEvent.ModifyBakingResult。 */
  @SuppressWarnings({"unchecked", "rawtypes"})
  @WrapOperation(
    method = "loadModels",
    at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenCombine(Ljava/util/concurrent/CompletionStage;Ljava/util/function/BiFunction;)Ljava/util/concurrent/CompletableFuture;"))
  private static CompletableFuture neocompat$wrapThenCombine(
      CompletableFuture instance, CompletionStage other,
      BiFunction combiner, Operation<CompletableFuture> original,
      @Local MaterialBaker materialBaker,
      @Local(argsOnly = true, ordinal = 0) SpriteLoader.Preparations blockAtlas,
      @Local(argsOnly = true, ordinal = 1) SpriteLoader.Preparations itemAtlas,
      @Local(argsOnly = true) ModelBakery bakery) {
    BiFunction wrapped = (bakingResult, bakedModels) -> {
      ModelBakeCompat.onModifyBakingResult((ModelBakery.BakingResult) bakingResult, bakery, materialBaker, blockAtlas, itemAtlas);
      return combiner.apply(bakingResult, bakedModels);
    };
    return original.call(instance, other, wrapped);
  }

  /**  模型应用到管理器时广播 ModelEvent.BakingCompleted。 */
  @Inject(method = "apply", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/model/ModelBakery$BakingResult;itemStackModels()Ljava/util/Map;"))
  private void neocompat$fireBakingCompleted(CallbackInfo ci, @Local ModelBakery.BakingResult bakedModels) {
    ModelBakeCompat.onBakingCompleted((ModelManager) (Object) this, bakedModels);
  }
}

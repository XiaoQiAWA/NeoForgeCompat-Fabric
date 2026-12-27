package cn.neoforged.neoforge.compat.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import cn.neoforged.neoforge.client.event.RenderLivingEvent;
import cn.neoforged.neoforge.client.event.RenderPlayerEvent;
import cn.neoforged.neoforge.client.renderstate.ICompatRenderState;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Freecode) 在生物渲染前后广播 RenderLivingEvent / RenderPlayerEvent。 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
  @SuppressWarnings({"unchecked", "rawtypes"})
  @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
  private void neocompat$fireRenderPre(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                       CameraRenderState camera, CallbackInfo ci) {
    float partialTick = ((ICompatRenderState) (Object) state).neocompat$getPartialTick();
    LivingEntityRenderer<T, S, M> self = (LivingEntityRenderer<T, S, M>) (Object) this;
    if ((Object) this instanceof AvatarRenderer<?> avatarRenderer) {
      RenderPlayerEvent.Pre event = new RenderPlayerEvent.Pre(
          (AvatarRenderState) state, (AvatarRenderer) avatarRenderer, partialTick, poseStack, submitNodeCollector);
      NeoForgeRegistrationBridge.post(event);
      if (event.isCanceled()) {
        ci.cancel();
        return;
      }
    }
    RenderLivingEvent.Pre<T, S, M> event = new RenderLivingEvent.Pre<>(state, self, partialTick, poseStack, submitNodeCollector);
    NeoForgeRegistrationBridge.post(event);
    if (event.isCanceled()) {
      ci.cancel();
    }
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Inject(method = "submit", at = @At("TAIL"))
  private void neocompat$fireRenderPost(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector,
                                        CameraRenderState camera, CallbackInfo ci) {
    float partialTick = ((ICompatRenderState) (Object) state).neocompat$getPartialTick();
    LivingEntityRenderer<T, S, M> self = (LivingEntityRenderer<T, S, M>) (Object) this;
    NeoForgeRegistrationBridge.post(new RenderLivingEvent.Post<>(state, self, partialTick, poseStack, submitNodeCollector));
    if ((Object) this instanceof AvatarRenderer<?> avatarRenderer) {
      NeoForgeRegistrationBridge.post(new RenderPlayerEvent.Post(
          (AvatarRenderState) state, (AvatarRenderer) avatarRenderer, partialTick, poseStack, submitNodeCollector));
    }
  }
}

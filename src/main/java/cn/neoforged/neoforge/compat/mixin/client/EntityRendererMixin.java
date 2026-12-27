package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.client.renderstate.ICompatRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** (Freecode) 提取实体渲染状态时记录部分刻与对应实体。 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
  @Inject(method = "extractRenderState", at = @At("HEAD"))
  private void neocompat$storePartialTick(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
    ICompatRenderState compat = (ICompatRenderState) state;
    compat.neocompat$setPartialTick(partialTicks);
    compat.neocompat$setEntity(entity);
  }
}

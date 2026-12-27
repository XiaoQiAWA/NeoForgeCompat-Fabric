package cn.neoforged.neoforge.compat.mixin.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import cn.neoforged.neoforge.client.renderstate.ICompatRenderState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** (Freecode) 让实体渲染状态携带当前部分刻与对应实体，供渲染事件使用。 */
@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements ICompatRenderState {
  @Unique private float neocompat$partialTick;
  @Unique private @Nullable Entity neocompat$entity;

  @Override
  public float neocompat$getPartialTick() {
    return this.neocompat$partialTick;
  }

  @Override
  public void neocompat$setPartialTick(float partialTick) {
    this.neocompat$partialTick = partialTick;
  }

  @Override
  public @Nullable Entity neocompat$getEntity() {
    return this.neocompat$entity;
  }

  @Override
  public void neocompat$setEntity(@Nullable Entity entity) {
    this.neocompat$entity = entity;
  }
}

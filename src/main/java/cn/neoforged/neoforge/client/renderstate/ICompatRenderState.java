package cn.neoforged.neoforge.client.renderstate;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** (Freecode) 兼容层附加到 EntityRenderState 的字段访问接口。 */
public interface ICompatRenderState {
  float neocompat$getPartialTick();

  void neocompat$setPartialTick(float partialTick);

  /** 26.4 的 EntityRenderState 不再持有实体，这里在提取时记录，供渲染事件查询。 */
  @Nullable
  Entity neocompat$getEntity();

  void neocompat$setEntity(@Nullable Entity entity);
}

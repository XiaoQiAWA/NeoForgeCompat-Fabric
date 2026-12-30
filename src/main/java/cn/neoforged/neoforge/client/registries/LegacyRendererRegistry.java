package cn.neoforged.neoforge.client.registries;

import java.util.Objects;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * (Freecode) 26.4 把实体/方块实体渲染器改为客户端注册表引导注册。
 * 兼容层保留旧式“按类型注册”入口，在客户端初始化阶段写入尚未冻结的注册表。
 */
public final class LegacyRendererRegistry {
  private LegacyRendererRegistry() {
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
    WritableRegistry<EntityRendererProvider<?>> registry =
      (WritableRegistry<EntityRendererProvider<?>>) (Object) BuiltInClientRegistries.ENTITY_RENDERER;
    ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(
      ClientRegistries.ENTITY_RENDERER,
      Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> "Unregistered entity type: " + type));
    Registry.register(registry, key, provider);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static <T extends BlockEntity, S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void registerBlockEntityRenderer(
      BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
    WritableRegistry<BlockEntityRendererProvider<?, ?>> registry =
      (WritableRegistry<BlockEntityRendererProvider<?, ?>>) (Object) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER;
    ResourceKey<BlockEntityRendererProvider<?, ?>> key = ResourceKey.create(
      ClientRegistries.BLOCK_ENTITY_RENDERER,
      Objects.requireNonNull(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> "Unregistered block entity type: " + type));
    Registry.register(registry, key, provider);
  }
}

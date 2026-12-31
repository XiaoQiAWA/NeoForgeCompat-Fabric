package cn.neoforged.neoforge.client.gui.map;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：地图装饰渲染器管理器。
 *
 * <p>NeoForge 原版通过 MapDecorationRenderState.type 字段分发装饰渲染器；
 * 原版 26.4 的 MapDecorationRenderState 无 type 字段，兼容层仅保留注册表查询。</p>
 */
@ApiStatus.Internal
public final class MapDecorationRendererManager {
    private static final Map<MapDecorationType, IMapDecorationRenderer> RENDERERS = new IdentityHashMap<>();

    private MapDecorationRendererManager() {}

    public static boolean render(
            MapRenderState.MapDecorationRenderState decorationRenderState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            MapRenderState mapRenderState,
            TextureAtlas decorationSprites,
            boolean inItemFrame,
            int packedLight,
            int index) {
        // 兼容层：原版 26.4 的 MapDecorationRenderState 无 type 字段；无法分发渲染器
        return false;
    }

    public static void updateMapping(Registry<IMapDecorationRenderer> registry) {
        RENDERERS.clear();
        registry.listElements().forEach(holder -> {
            MapDecorationType decorationType = BuiltInRegistries.MAP_DECORATION_TYPE.getValue(holder.key().identifier());
            if (decorationType != null) {
                RENDERERS.put(decorationType, holder.value());
            }
        });
    }
}

package cn.neoforged.neoforge.common.world.poi;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.fml.ModLoader;
import org.jetbrains.annotations.ApiStatus;

import java.util.Set;

/**
 * NeoForge 兼容层：POI 类型扩展器。
 *
 * <p>NeoForge 原版通过 mixin 访问器向原版 POI 状态映射注入自定义方块状态；
 * 原版 26.4 的 PoiType 是不可变 record，兼容层仅广播事件，注册操作为无操作。</p>
 */
@ApiStatus.Internal
public final class PoiTypeExtender {
    public static void extendPoiTypes() {
        ModLoader.postEvent(new ExtendPoiTypesEvent(PoiTypeExtender::register));
    }

    private static void register(ResourceKey<PoiType> typeKey, Set<BlockState> states) {
        // 兼容层：原版 PoiType 不可变，无法注入额外状态
    }

    private PoiTypeExtender() {
    }
}

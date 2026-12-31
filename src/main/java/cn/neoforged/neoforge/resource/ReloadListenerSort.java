package cn.neoforged.neoforge.resource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import cn.neoforged.neoforge.event.SortedReloadListenerEvent;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：重载监听器排序。
 *
 * <p>原版用依赖图做拓扑排序；兼容层的事件没有暴露图结构，这里退化为
 * "注册表插入顺序"的稳定排序，保证 API 形状可用。</p>
 */
@ApiStatus.Internal
public class ReloadListenerSort {
    /**
     * 对事件的监听器注册表做稳定排序并返回结果列表。
     */
    public static List<PreparableReloadListener> sort(SortedReloadListenerEvent event) {
        return sortListeners(event.getRegistry());
    }

    /**
     * 实现说明：NeoForge 会对悬空监听器补一条与最后一个原版监听器的依赖边，
     * 再做带环检测的拓扑排序；兼容层无图结构，直接按注册顺序返回。
     */
    public static List<PreparableReloadListener> sortListeners(Map<Identifier, PreparableReloadListener> registry) {
        return new ArrayList<>(registry.values());
    }
}
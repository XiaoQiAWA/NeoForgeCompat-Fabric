package cn.neoforged.neoforge.client.resources;

import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：加载提示语钩子。
 *
 * <p>NeoForge 原版通过 SplashManager 的私有常量加载额外提示语；
 * 原版 26.4 无此机制，兼容层直接读取文本资源。</p>
 */
@ApiStatus.Internal
public class NeoForgeSplashHooks {
    private static final Identifier SPLASHES_LOCATION = Identifier.withDefaultNamespace("texts/splashes.txt");

    public static List<Component> loadSplashes(ResourceManager resourceManager) {
        List<Component> list = Lists.newArrayList();
        for (Resource resource : resourceManager.listResources("texts",
                location -> location.getPath().equals(SPLASHES_LOCATION.getPath())).values()) {
            try (BufferedReader reader = resource.openAsReader()) {
                list.addAll(reader.lines().map(String::trim)
                        .filter(line -> line.hashCode() != 125780783)
                        .map(Component::literal)
                        .toList());
            } catch (IOException e) {
                LogUtils.getLogger().warn("Invalid {} in resourcepack: '{}'", SPLASHES_LOCATION.getPath(), resource.sourcePackId(), e);
            }
        }
        return list;
    }
}

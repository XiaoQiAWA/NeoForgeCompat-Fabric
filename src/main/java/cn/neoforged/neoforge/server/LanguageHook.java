package cn.neoforged.neoforge.server;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.ApiStatus;

/**
 * NeoForge 兼容层：语言文件加载钩子。
 *
 * <p>NeoForge 原版通过 server.getServerResources() 加载模组语言文件；
 * 原版 26.4 的 MinecraftServer 无此公开访问器，兼容层仅加载内建语言文件。</p>
 */
@ApiStatus.Internal
public class LanguageHook {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map<String, String> defaultLanguageTable = new HashMap<>();
    private static Map<String, Component> defaultLanguageComponentTable = new HashMap<>();
    private static Map<String, String> modTable = new HashMap<>();
    private static Map<String, Component> modComponentTable = new HashMap<>();

    public static void captureLanguageMap(Map<String, String> table, Map<String, Component> componentTable) {
        defaultLanguageTable = table;
        defaultLanguageComponentTable = componentTable;
        if (!modTable.isEmpty()) {
            defaultLanguageTable.putAll(modTable);
        }
        if (!modComponentTable.isEmpty()) {
            defaultLanguageComponentTable.putAll(modComponentTable);
        }
    }

    public static void loadBuiltinLanguages() {
        modTable = new HashMap<>(5000);
        final ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        try (InputStream input = classLoader.getResourceAsStream("assets/minecraft/lang/en_us.json")) {
            assert input != null;
            Language.loadFromJson(input, (key, value) -> modTable.put(key, value));
        } catch (Exception exception) {
            LOGGER.warn("Failed to load built-in language file for Minecraft", exception);
        }

        try (InputStream input = classLoader.getResourceAsStream("assets/neoforge/lang/en_us.json")) {
            assert input != null;
            Language.loadFromJson(input, (key, value) -> modTable.put(key, value));
        } catch (Exception exception) {
            LOGGER.warn("Failed to load built-in language file for NeoForge", exception);
        }

        defaultLanguageTable.putAll(modTable);
    }

    static void loadModLanguages(MinecraftServer server) {
        // 兼容层：原版 26.4 的 MinecraftServer 无公开 ResourceManager 访问器；
        // 模组语言文件由 Fabric 加载器自行处理，此处仅保留 API 形状
        modTable = new HashMap<>(5000);
        modComponentTable = new HashMap<>();
        defaultLanguageTable.putAll(modTable);
        defaultLanguageComponentTable.putAll(modComponentTable);
    }
}

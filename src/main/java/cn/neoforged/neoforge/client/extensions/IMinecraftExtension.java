package cn.neoforged.neoforge.client.extensions;

import java.util.Locale;
import net.minecraft.client.Minecraft;

/**
 * NeoForge 兼容层：Minecraft 扩展。
 *
 * <p>NeoForge 原版通过 LanguageManager.getJavaLocale 获取玩家语言；
 * 原版 26.4 无此方法，兼容层用语言代码构造 Locale。</p>
 */
public interface IMinecraftExtension {
    private Minecraft self() {
        return (Minecraft) this;
    }

    /**
     * 获取玩家设置的语言区域。
     * 用于创建字符串与数字格式化器。
     */
    default Locale getLocale() {
        // 兼容层：LanguageManager 无 getJavaLocale；用 selected 语言代码构造
        String selected = self().getLanguageManager().getSelected();
        Locale locale = Locale.forLanguageTag(selected);
        return locale == null || locale.getLanguage().isEmpty() ? Locale.ROOT : locale;
    }
}

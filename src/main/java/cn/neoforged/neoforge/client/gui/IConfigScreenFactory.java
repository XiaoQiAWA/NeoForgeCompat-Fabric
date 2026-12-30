package cn.neoforged.neoforge.client.gui;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import cn.neoforged.fml.ModContainer;

/**
 * (Freecode) NeoForge 兼容层：模组配置界面工厂。
 *
 * <p>模组通过 {@code ModLoadingContext.registerExtensionPoint} 注册；兼容层保存工厂，
 * 并可通过客户端命令 {@code /neoforge config <modid>} 实际打开该配置界面。</p>
 */
@FunctionalInterface
public interface IConfigScreenFactory {
  Screen createScreen(Minecraft minecraft, Screen parentScreen);

  static IConfigScreenFactory of(ModContainer mod, Function<Screen, Screen> screenFunction) {
    return (minecraft, parentScreen) -> screenFunction.apply(parentScreen);
  }
}

package cn.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** NeoForge 兼容层：可渲染的 GUI 图层回调。 */
@FunctionalInterface
public interface GuiLayer {
  void render(GuiGraphicsExtractor guiGraphics);
}

package cn.neoforged.neoforge.client.gui.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * NeoForge 兼容层：扩展按钮。
 *
 * <p>NeoForge 原版补丁修复了按钮绘制的若干问题（任意尺寸无间隙、文本溢出省略号）。
 * 兼容层保留构造入口，绘制走原版按钮逻辑。</p>
 *
 * @author bspkrs
 */
public class ExtendedButton extends Button {
    public ExtendedButton(int xPos, int yPos, int width, int height, Component displayString, OnPress handler) {
        this(xPos, yPos, width, height, displayString, handler, DEFAULT_NARRATION);
    }

    public ExtendedButton(int xPos, int yPos, int width, int height, Component displayString, OnPress handler, CreateNarration createNarration) {
        super(xPos, yPos, width, height, displayString, handler, createNarration);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics) {
        // 兼容层：使用原版按钮绘制逻辑
        this.extractDefaultSprite(graphics);
        this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
    }
}

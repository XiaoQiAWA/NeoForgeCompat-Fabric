package cn.neoforged.neoforge.compat.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.client.ClientHooks;
import cn.neoforged.neoforge.client.extensions.IGuiGraphicsExtractorExtension;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2ic;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** (Freecode) 运行期给 GUI 图形提取器补上渲染状态提交入口与工具提示事件。 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin implements IGuiGraphicsExtractorExtension {
  @Shadow @Final private Minecraft minecraft;
  @Shadow @Final private Matrix3x2fStack pose;
  @Shadow private @Nullable Runnable deferredTooltip;

  @Unique private ItemStack neocompat$tooltipStack = ItemStack.EMPTY;
  @Unique private final Map<List<ClientTooltipComponent>, ItemStack> neocompat$tooltipStacks = new IdentityHashMap<>();

  @Shadow
  public abstract int guiWidth();

  @Shadow
  public abstract int guiHeight();

  @Shadow
  private void setTooltipForNextFrameInternal(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
      ClientTooltipPositioner positioner, @Nullable Identifier style, boolean replaceExisting) {
    throw new AssertionError();
  }

  @Shadow
  private void setTooltipForNextFrameInternal(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
      ClientTooltipPositioner positioner, @Nullable Identifier style, boolean replaceExisting, int linesBeforeExtraSpace) {
    throw new AssertionError();
  }

  @WrapMethod(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V")
  private void neocompat$setItemTooltip(Font font, ItemStack itemStack, int xo, int yo, Operation<Void> original) {
    this.neocompat$tooltipStack = itemStack;
    try {
      List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponents(
          itemStack, Screen.getTooltipFromItem(this.minecraft, itemStack), itemStack.getTooltipImage(),
          xo, this.guiWidth(), this.guiHeight(), font);
      this.setTooltipForNextFrameInternal(font, components, xo, yo, DefaultTooltipPositioner.INSTANCE,
          itemStack.get(DataComponents.TOOLTIP_STYLE), false, 1);
    } finally {
      this.neocompat$tooltipStack = ItemStack.EMPTY;
    }
  }

  @WrapMethod(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;II)V")
  private void neocompat$setItemTooltipPositioned(Font font, ItemStack itemStack, ClientTooltipPositioner positioner,
      int xo, int yo, Operation<Void> original) {
    this.neocompat$tooltipStack = itemStack;
    try {
      List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponents(
          itemStack, Screen.getTooltipFromItem(this.minecraft, itemStack), itemStack.getTooltipImage(),
          xo, this.guiWidth(), this.guiHeight(), font);
      this.setTooltipForNextFrameInternal(font, components, xo, yo, positioner,
          itemStack.get(DataComponents.TOOLTIP_STYLE), false, 1);
    } finally {
      this.neocompat$tooltipStack = ItemStack.EMPTY;
    }
  }

  @WrapMethod(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V")
  private void neocompat$setTextTooltip(Font font, List<Component> texts, Optional<TooltipComponent> optionalImage,
      int xo, int yo, @Nullable Identifier style, Operation<Void> original) {
    List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponents(
        this.neocompat$tooltipStack, texts, optionalImage, xo, this.guiWidth(), this.guiHeight(), font);
    this.setTooltipForNextFrameInternal(font, components, xo, yo, DefaultTooltipPositioner.INSTANCE, style, false, 0);
  }

  @WrapMethod(method = "setComponentTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/resources/Identifier;)V")
  private void neocompat$setComponentTooltip(Font font, List<Component> lines, int xo, int yo,
      @Nullable Identifier style, Operation<Void> original) {
    List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponents(
        this.neocompat$tooltipStack, lines, xo, this.guiWidth(), this.guiHeight(), font);
    this.setTooltipForNextFrameInternal(font, components, xo, yo, DefaultTooltipPositioner.INSTANCE, style, false);
  }

  @WrapMethod(method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ZI)V")
  private void neocompat$captureTooltipStack(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
      ClientTooltipPositioner positioner, @Nullable Identifier style, boolean replaceExisting, int linesBeforeExtraSpace,
      Operation<Void> original) {
    if (this.deferredTooltip == null || replaceExisting) {
      this.neocompat$tooltipStacks.clear();
      this.neocompat$tooltipStacks.put(lines, this.neocompat$tooltipStack);
    }
    original.call(font, lines, xo, yo, positioner, style, replaceExisting, linesBeforeExtraSpace);
  }

  @WrapMethod(method = "tooltip")
  private void neocompat$renderTooltip(Font font, List<ClientTooltipComponent> lines, int xo, int yo,
      ClientTooltipPositioner positioner, @Nullable Identifier style, int linesBeforeExtraSpace,
      Operation<Void> original) {
    ItemStack tooltipStack = this.neocompat$tooltipStacks.getOrDefault(lines, this.neocompat$tooltipStack);
    GuiGraphicsExtractor self = (GuiGraphicsExtractor) (Object) this;
    var preEvent = ClientHooks.onRenderTooltipPre(tooltipStack, self, xo, yo, this.guiWidth(), this.guiHeight(),
        lines, font, positioner);
    if (preEvent.isCanceled()) {
      return;
    }

    font = preEvent.getFont();
    xo = preEvent.getX();
    yo = preEvent.getY();

    boolean hasExtraSpace = linesBeforeExtraSpace > 0 && linesBeforeExtraSpace < lines.size();
    int lastLineBeforeExtraSpace = linesBeforeExtraSpace - 1;
    int textWidth = 0;
    int tempHeight = hasExtraSpace ? 0 : -2;

    for (ClientTooltipComponent line : lines) {
      int lineWidth = line.getWidth(font);
      if (lineWidth > textWidth) {
        textWidth = lineWidth;
      }
      tempHeight += line.getHeight(font);
    }

    int w = textWidth;
    int h = tempHeight;
    Vector2ic positionedTooltip = positioner.positionTooltip(this.guiWidth(), this.guiHeight(), xo, yo, w, h);
    int x = positionedTooltip.x();
    int y = positionedTooltip.y();
    this.pose.pushMatrix();
    style = ClientHooks.onRenderTooltipTexture(tooltipStack, self, x, y, font, lines, style).getTexture();
    TooltipRenderUtil.extractTooltipBackground(self, x, y, w, h, style);
    int localY = y;

    for (int i = 0; i < lines.size(); i++) {
      ClientTooltipComponent line = lines.get(i);
      line.extractText(self, font, x, localY);
      localY += line.getHeight(font) + (hasExtraSpace && i == lastLineBeforeExtraSpace ? 2 : 0);
    }

    localY = y;

    for (int i = 0; i < lines.size(); i++) {
      ClientTooltipComponent line = lines.get(i);
      line.extractImage(font, x, localY, w, h, self);
      localY += line.getHeight(font) + (hasExtraSpace && i == lastLineBeforeExtraSpace ? 2 : 0);
    }

    this.pose.popMatrix();
  }
}

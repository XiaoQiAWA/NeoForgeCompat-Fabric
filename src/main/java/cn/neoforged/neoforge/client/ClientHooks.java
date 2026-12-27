package cn.neoforged.neoforge.client;

import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import cn.neoforged.neoforge.client.gui.PictureInPictureRendererRegistration;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.ArrayList;
import java.util.List;

/** NeoForge 兼容层：客户端钩子集合。 */
public final class ClientHooks {
  private ClientHooks() {
  }

  /** 收集画中画渲染器实例。 */
  public static List<PictureInPictureRenderer<?>> gatherPictureInPictureRenderers(
      List<PictureInPictureRendererRegistration<?>> vanillaRenderers) {
    List<PictureInPictureRenderer<?>> renderers = new ArrayList<>(vanillaRenderers.size());
    for (PictureInPictureRendererRegistration<?> registration : vanillaRenderers) {
      renderers.add(registration.factory().get());
    }
    return renderers;
  }

  /** 注册实体模型层定义（转发到 Fabric 的模型层注册表）。 */
  public static void registerLayerDefinition(net.minecraft.client.model.geom.ModelLayerLocation location,
                                             java.util.function.Supplier<net.minecraft.client.model.geom.builders.LayerDefinition> supplier) {
    net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer(location, supplier::get);
  }

  /** 触发渲染管线注册事件。 */
  public static void registerRenderPipelines(RegisterRenderPipelinesEvent.Registrar registrar) {
    NeoForge.EVENT_BUS.post(new RegisterRenderPipelinesEvent(registrar));
  }

  /**  向替换用的盔甲模型复制原模型的部件变换与可见性。 */
  public static void copyModelProperties(net.minecraft.client.model.HumanoidModel<?> original,
                                        net.minecraft.client.model.HumanoidModel<?> replacement) {
    copyModelPartProperties(original.head, replacement.head);
    copyModelPartProperties(original.hat, replacement.hat);
    copyModelPartProperties(original.body, replacement.body);
    copyModelPartProperties(original.rightArm, replacement.rightArm);
    copyModelPartProperties(original.leftArm, replacement.leftArm);
    copyModelPartProperties(original.rightLeg, replacement.rightLeg);
    copyModelPartProperties(original.leftLeg, replacement.leftLeg);
  }

  /**  复制单个模型部件的姿态与缩放。 */
  private static void copyModelPartProperties(net.minecraft.client.model.geom.ModelPart original,
                                              net.minecraft.client.model.geom.ModelPart replacement) {
    replacement.visible = original.visible;
    replacement.x = original.x;
    replacement.y = original.y;
    replacement.z = original.z;
    replacement.xRot = original.xRot;
    replacement.yRot = original.yRot;
    replacement.zRot = original.zRot;
    replacement.xScale = original.xScale;
    replacement.yScale = original.yScale;
    replacement.zScale = original.zScale;
  }

  /** 查询盔甲层贴图，未注册扩展时回退到原版贴图。 */
  public static net.minecraft.resources.Identifier getArmorTexture(net.minecraft.world.item.ItemStack stack,
                                                                  net.minecraft.client.resources.model.EquipmentClientInfo.LayerType type,
                                                                  net.minecraft.client.resources.model.EquipmentClientInfo.Layer layer,
                                                                  net.minecraft.resources.Identifier fallback) {
    net.minecraft.resources.Identifier texture =
      cn.neoforged.neoforge.client.extensions.common.ClientExtensionsManager.item(stack.getItem())
        .getArmorTexture(stack, type, layer, fallback);
    return texture == null ? fallback : texture;
  }

  // (Freecode) 以下为 26.4 客户端输入/界面事件的广播入口，供 compat mixin 调用

  public static boolean onScreenMouseClickedPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Pre(screen, event, doubleClick);
    return NeoForge.EVENT_BUS.post(e).isCanceled();
  }

  public static boolean onScreenMouseClickedPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick, boolean handled) {
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseButtonPressed.Post(screen, event, doubleClick, handled);
    NeoForge.EVENT_BUS.post(e);
    return e.getClickResult();
  }

  public static boolean onScreenMouseReleasedPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event) {
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Pre(screen, event);
    return NeoForge.EVENT_BUS.post(e).isCanceled();
  }

  public static boolean onScreenMouseReleasedPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event, boolean handled) {
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseButtonReleased.Post(screen, event, handled);
    NeoForge.EVENT_BUS.post(e);
    return e.getReleaseResult();
  }

  public static boolean onScreenMouseDragPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseDragged.Pre(screen, event, dragX, dragY);
    return NeoForge.EVENT_BUS.post(e).isCanceled();
  }

  public static void onScreenMouseDragPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.MouseDragged.Post(screen, event, dragX, dragY));
  }

  public static boolean onScreenMouseScrollPre(net.minecraft.client.MouseHandler mouseHandler,
      net.minecraft.client.gui.screens.Screen screen, double deltaX, double deltaY) {
    var window = screen.getMinecraft().getWindow();
    var e = new cn.neoforged.neoforge.client.event.ScreenEvent.MouseScrolled.Pre(
        screen, mouseHandler.getScaledXPos(window), mouseHandler.getScaledYPos(window), deltaX, deltaY);
    return NeoForge.EVENT_BUS.post(e).isCanceled();
  }

  public static void onScreenMouseScrollPost(net.minecraft.client.MouseHandler mouseHandler,
      net.minecraft.client.gui.screens.Screen screen, double deltaX, double deltaY) {
    var window = screen.getMinecraft().getWindow();
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.MouseScrolled.Post(
        screen, mouseHandler.getScaledXPos(window), mouseHandler.getScaledYPos(window), deltaX, deltaY));
  }

  public static boolean onScreenKeyPressedPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.KeyEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Pre(screen, event)).isCanceled();
  }

  public static boolean onScreenKeyPressedPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.KeyEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.KeyPressed.Post(screen, event)).isCanceled();
  }

  public static boolean onScreenKeyReleasedPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.KeyEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.KeyReleased.Pre(screen, event)).isCanceled();
  }

  public static boolean onScreenKeyReleasedPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.KeyEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.KeyReleased.Post(screen, event)).isCanceled();
  }

  public static boolean onScreenCharTypedPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.CharacterEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.CharacterTyped.Pre(screen, event)).isCanceled();
  }

  public static void onScreenCharTypedPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.CharacterEvent event) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.CharacterTyped.Post(screen, event));
  }

  public static boolean onScreenPreeditPre(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.PreeditEvent event) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.Preedit.Pre(screen, event)).isCanceled();
  }

  public static void onScreenPreeditPost(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.input.PreeditEvent event) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.Preedit.Post(screen, event));
  }

  public static boolean onMouseButtonPre(net.minecraft.client.input.MouseButtonInfo info, int action) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre(info, action)).isCanceled();
  }

  public static void onMouseButtonPost(net.minecraft.client.input.MouseButtonInfo info, int action) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.InputEvent.MouseButton.Post(info, action));
  }

  public static boolean onMouseScroll(net.minecraft.client.MouseHandler mouseHandler, double deltaX, double deltaY,
      org.joml.Vector2ic accumulated) {
    var window = net.minecraft.client.Minecraft.getInstance().getWindow();
    var e = new cn.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent(
        deltaX, deltaY, accumulated, mouseHandler.getScaledXPos(window), mouseHandler.getScaledYPos(window));
    return NeoForge.EVENT_BUS.post(e).isCanceled();
  }

  public static void onKeyInput(net.minecraft.client.input.KeyEvent event, int action) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.InputEvent.Key(event, action));
  }

  // (Freecode) 以下为 26.4 工具提示事件的广播入口，供 compat mixin 调用

  public static net.minecraft.client.gui.Font getTooltipFont(net.minecraft.world.item.ItemStack stack,
      net.minecraft.client.gui.Font fallbackFont) {
    return getStackFont(stack, cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext.TOOLTIP, fallbackFont);
  }

  public static net.minecraft.client.gui.Font getItemCountFont(net.minecraft.world.item.ItemStack stack,
      net.minecraft.client.gui.Font fallbackFont) {
    return getStackFont(stack, cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext.ITEM_COUNT, fallbackFont);
  }

  public static net.minecraft.client.gui.Font getSelectedNameFont(net.minecraft.world.item.ItemStack stack,
      net.minecraft.client.gui.Font fallbackFont) {
    return getStackFont(stack, cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext.SELECTED_ITEM_NAME, fallbackFont);
  }

  private static net.minecraft.client.gui.Font getStackFont(net.minecraft.world.item.ItemStack stack,
      cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext context,
      net.minecraft.client.gui.Font fallbackFont) {
    net.minecraft.client.gui.Font stackFont =
        cn.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(stack).getFont(stack, context);
    return stackFont == null ? fallbackFont : stackFont;
  }

  public static cn.neoforged.neoforge.client.event.RenderTooltipEvent.Pre onRenderTooltipPre(
      net.minecraft.world.item.ItemStack stack, net.minecraft.client.gui.GuiGraphicsExtractor graphics,
      int x, int y, int screenWidth, int screenHeight,
      java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> components,
      net.minecraft.client.gui.Font fallbackFont,
      net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner positioner) {
    var event = new cn.neoforged.neoforge.client.event.RenderTooltipEvent.Pre(
        stack, graphics, x, y, screenWidth, screenHeight, getTooltipFont(stack, fallbackFont), components, positioner);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  public static cn.neoforged.neoforge.client.event.RenderTooltipEvent.Texture onRenderTooltipTexture(
      net.minecraft.world.item.ItemStack stack, net.minecraft.client.gui.GuiGraphicsExtractor graphics,
      int x, int y, net.minecraft.client.gui.Font font,
      java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> components,
      net.minecraft.resources.@org.jspecify.annotations.Nullable Identifier texture) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.RenderTooltipEvent.Texture(
        stack, graphics, x, y, font, components, texture));
  }

  public static java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> gatherTooltipComponents(
      net.minecraft.world.item.ItemStack stack, java.util.List<? extends net.minecraft.network.chat.FormattedText> textElements,
      int mouseX, int screenWidth, int screenHeight, net.minecraft.client.gui.Font fallbackFont) {
    return gatherTooltipComponents(stack, textElements, java.util.Optional.empty(), mouseX, screenWidth, screenHeight, fallbackFont);
  }

  public static java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> gatherTooltipComponents(
      net.minecraft.world.item.ItemStack stack, java.util.List<? extends net.minecraft.network.chat.FormattedText> textElements,
      java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> itemComponent,
      int mouseX, int screenWidth, int screenHeight, net.minecraft.client.gui.Font fallbackFont) {
    java.util.List<com.mojang.datafixers.util.Either<net.minecraft.network.chat.FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>> elements =
        textElements.stream()
            .map((java.util.function.Function<net.minecraft.network.chat.FormattedText, com.mojang.datafixers.util.Either<net.minecraft.network.chat.FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>>) com.mojang.datafixers.util.Either::left)
            .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
    itemComponent.ifPresent(c -> elements.add(elements.isEmpty() ? 0 : 1, com.mojang.datafixers.util.Either.right(c)));
    return gatherTooltipComponentsFromElements(stack, elements, mouseX, screenWidth, screenHeight, fallbackFont);
  }

  public static java.util.List<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> gatherTooltipComponentsFromElements(
      net.minecraft.world.item.ItemStack stack,
      java.util.List<com.mojang.datafixers.util.Either<net.minecraft.network.chat.FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>> elements,
      int mouseX, int screenWidth, int screenHeight, net.minecraft.client.gui.Font fallbackFont) {
    net.minecraft.client.gui.Font font = getTooltipFont(stack, fallbackFont);

    var event = new cn.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents(stack, screenWidth, screenHeight, elements, -1);
    NeoForge.EVENT_BUS.post(event);
    if (event.isCanceled()) {
      return java.util.List.of();
    }

    int tooltipTextWidth = event.getTooltipElements().stream()
        .mapToInt(either -> either.map(font::width, component -> 0))
        .max()
        .orElse(0);

    boolean needsWrap = false;

    int tooltipX = mouseX + 12;
    if (tooltipX + tooltipTextWidth + 4 > screenWidth) {
      tooltipX = mouseX - 16 - tooltipTextWidth;
      if (tooltipX < 4) {
        if (mouseX > screenWidth / 2) {
          tooltipTextWidth = mouseX - 12 - 8;
        } else {
          tooltipTextWidth = screenWidth - 16 - mouseX;
        }
        needsWrap = true;
      }
    }

    if (event.getMaxWidth() > 0 && tooltipTextWidth > event.getMaxWidth()) {
      tooltipTextWidth = event.getMaxWidth();
      needsWrap = true;
    }

    int tooltipTextWidthF = tooltipTextWidth;
    if (needsWrap) {
      return event.getTooltipElements().stream()
          .flatMap(either -> either.map(
              text -> splitTooltipLine(text, font, tooltipTextWidthF),
              component -> java.util.stream.Stream.of(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(component))))
          .toList();
    }
    return event.getTooltipElements().stream()
        .map(either -> either.map(
            text -> net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent.create(
                text instanceof net.minecraft.network.chat.Component component
                    ? component.getVisualOrderText()
                    : net.minecraft.locale.Language.getInstance().getVisualOrder(text)),
            net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent::create))
        .toList();
  }

  private static java.util.stream.Stream<net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent> splitTooltipLine(
      net.minecraft.network.chat.FormattedText text, net.minecraft.client.gui.Font font, int maxWidth) {
    if (text instanceof net.minecraft.network.chat.Component component && component.getString().isEmpty()) {
      return java.util.stream.Stream.of(component.getVisualOrderText())
          .map(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent::create);
    }
    return font.split(text, maxWidth).stream()
        .map(net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent::create);
  }

  /** (Freecode) 界面渲染入口：依次触发 Render.Pre（可取消）、渲染、Render.Post。 */
  public static void extractScreen(net.minecraft.client.gui.screens.Screen screen,
      net.minecraft.client.gui.GuiGraphicsExtractor graphics,
      java.util.function.Consumer<net.minecraft.client.gui.GuiGraphicsExtractor> render) {
    var pre = new cn.neoforged.neoforge.client.event.ScreenEvent.Render.Pre(screen, graphics);
    if (!NeoForge.EVENT_BUS.post(pre).isCanceled()) {
      render.accept(graphics);
    }
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.client.event.ScreenEvent.Render.Post(screen, graphics));
  }
}

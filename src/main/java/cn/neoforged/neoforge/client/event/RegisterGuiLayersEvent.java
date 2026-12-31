package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.neoforge.client.gui.GuiLayer;
import cn.neoforged.neoforge.client.gui.GuiLayerManager;
import cn.neoforged.neoforge.client.gui.VanillaGuiLayers;
import com.google.common.base.Preconditions;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.stream.IntStream;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：注册自定义 GUI 渲染图层的事件。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class RegisterGuiLayersEvent extends Event implements IModBusEvent {
    private final List<GuiLayerManager.NamedLayer> layers;

    public RegisterGuiLayersEvent(List<GuiLayerManager.NamedLayer> layers) {
        this.layers = layers;
    }

    /** 注册一个渲染在所有图层之下的图层。 */
    public void registerBelowAll(Identifier id, GuiLayer layer) {
        register(Ordering.BEFORE, null, id, layer);
    }

    /** 注册一个渲染在指定图层之下的图层。 */
    public void registerBelow(Identifier other, Identifier id, GuiLayer layer) {
        register(Ordering.BEFORE, other, id, layer);
    }

    /** 注册一个渲染在指定图层之上的图层。 */
    public void registerAbove(Identifier other, Identifier id, GuiLayer layer) {
        register(Ordering.AFTER, other, id, layer);
    }

    /** 注册一个渲染在所有图层之上的图层。 */
    public void registerAboveAll(Identifier id, GuiLayer layer) {
        register(Ordering.AFTER, null, id, layer);
    }

    /** 用新图层替换给定 id 的图层。 */
    public void replaceLayer(Identifier id, GuiLayer replacement) {
        wrapLayer(id, old -> replacement);
    }

    /**
     * 用新图层包装给定 id 的图层，例如对 pose stack 应用变换来移动或缩放图层。
     *
     * @throws IllegalArgumentException 若给定 id 的图层尚未注册
     */
    public void wrapLayer(Identifier id, UnaryOperator<GuiLayer> wrapper) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(wrapper);

        for (int i = 0; i < layers.size(); i++) {
            var layer = layers.get(i);
            if (layer.name().equals(id)) {
                var wrapped = wrapper.apply(layer.layer());
                Objects.requireNonNull(wrapped, "wrapping layer must not be null");
                layers.set(i, new GuiLayerManager.NamedLayer(id, wrapped));
                return;
            }
        }

        throw new IllegalArgumentException("Attempted to wrap layer with id '" + id + "', which does not exist!");
    }

    private void register(Ordering ordering, @Nullable Identifier other, Identifier key, GuiLayer layer) {
        Objects.requireNonNull(key);
        for (var namedLayer : layers) {
            Preconditions.checkArgument(!namedLayer.name().equals(key), "Layer already registered: " + key);
        }

        int insertPosition;
        if (other == null) {
            insertPosition = ordering == Ordering.BEFORE ? 0 : layers.size();
        } else {
            var otherIndex = IntStream.range(0, layers.size())
                    .filter(i -> layers.get(i).name().equals(other))
                    .findFirst();
            if (otherIndex.isEmpty()) {
                throw new IllegalArgumentException("Attempted to order against an unregistered layer " + other + ". Only order against vanilla's and your own.");
            }

            insertPosition = otherIndex.getAsInt() + (ordering == Ordering.BEFORE ? 0 : 1);
        }

        layers.add(insertPosition, new GuiLayerManager.NamedLayer(key, layer));
    }

    private enum Ordering {
        BEFORE, AFTER
    }
}

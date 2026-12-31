package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * NeoForge 兼容层：光标悬停在容器界面内的状态效果图标上时触发，可用于创建或修改提示框。
 */
public class GatherEffectScreenTooltipsEvent extends Event {
    protected final AbstractContainerScreen<?> screen;
    protected final MobEffectInstance effectInst;
    protected final List<Component> tooltip;

    public GatherEffectScreenTooltipsEvent(AbstractContainerScreen<?> screen, MobEffectInstance effectInst, List<Component> tooltip) {
        this.screen = screen;
        this.effectInst = effectInst;
        this.tooltip = new ArrayList<>(tooltip);
    }

    /** {@return 将渲染提示行所在的界面} */
    public AbstractContainerScreen<?> getScreen() {
        return this.screen;
    }

    /** {@return 正在绘制提示的效果实例} */
    public MobEffectInstance getEffectInstance() {
        return this.effectInst;
    }

    /**
     * {@return 可变的提示行列表} 列表为空时不渲染提示框。
     * 当悬停的效果组件默认无提示（效果信息完全可见）时，该列表初始为空。
     */
    public List<Component> getTooltip() {
        return this.tooltip;
    }
}

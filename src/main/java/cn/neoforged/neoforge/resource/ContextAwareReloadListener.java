package cn.neoforged.neoforge.resource;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import cn.neoforged.neoforge.common.conditions.ConditionalOps;
import cn.neoforged.neoforge.common.conditions.ICondition;

/**
 * NeoForge 兼容层：自动持有重载上下文的监听器基类。
 *
 * <p>上下文在 {@code reload} 期间可用；对 {@code SimplePreparableReloadListener}
 * 的子类，在 prepare 与 apply 两个阶段都可用。</p>
 */
public abstract class ContextAwareReloadListener implements PreparableReloadListener {
    private ICondition.IContext conditionContext = ICondition.IContext.EMPTY;

    private HolderLookup.Provider registryLookup = RegistryAccess.EMPTY;

    /** 内部注入：由重载管线在监听器执行前调用。 */
    public void injectContext(ICondition.IContext context, HolderLookup.Provider registryLookup) {
        this.conditionContext = context;
        this.registryLookup = registryLookup;
    }

    /** 返回条件上下文，不可用时返回 {@link IContext#EMPTY}。 */
    protected final ICondition.IContext getContext() {
        return this.conditionContext;
    }

    /** 返回注册表访问，不可用时返回 {@link RegistryAccess#EMPTY}。 */
    protected final HolderLookup.Provider getRegistryLookup() {
        return this.registryLookup;
    }

    /** 用当前上下文创建 {@link ConditionalOps}。 */
    protected final ConditionalOps<JsonElement> makeConditionalOps() {
        return new ConditionalOps<>(getRegistryLookup().createSerializationContext(JsonOps.INSTANCE), getContext());
    }

    protected final ConditionalOps<JsonElement> makeConditionalOps(DynamicOps<JsonElement> ops) {
        if (ops instanceof ConditionalOps<JsonElement> conditionalOps) {
            return conditionalOps;
        }
        if (ops instanceof RegistryOps<JsonElement> registryOps) {
            return new ConditionalOps<>(registryOps, getContext());
        }
        return makeConditionalOps();
    }
}
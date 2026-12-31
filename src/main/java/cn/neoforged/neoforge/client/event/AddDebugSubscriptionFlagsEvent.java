package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.loading.FMLEnvironment;
import it.unimi.dsi.fastutil.objects.ObjectBooleanBiConsumer;
import java.util.function.Supplier;
import net.minecraft.client.multiplayer.ClientDebugSubscriber;
import net.minecraft.util.debug.DebugSubscription;

/**
 * NeoForge 兼容层：注册客户端调试订阅标志的事件。
 *
 * <p>标志用于决定调试订阅何时允许注册并存储调试渲染器的值。若某调试订阅未注册标志，
 * 则视为始终禁用，不存储任何调试值。事件在 {@link ClientDebugSubscriber} 请求订阅时每 tick 触发。</p>
 */
public final class AddDebugSubscriptionFlagsEvent extends Event {
    private final ObjectBooleanBiConsumer<DebugSubscription<?>> registrar;

    public AddDebugSubscriptionFlagsEvent(ObjectBooleanBiConsumer<DebugSubscription<?>> registrar) {
        this.registrar = registrar;
    }

    /** 为给定调试订阅注册一个标志。 */
    public void addFlag(DebugSubscription<?> subscription, boolean flag) {
        registrar.accept(subscription, flag);
    }

    /** 为给定调试订阅注册一个标志（Supplier 形式）。 */
    public void addFlag(Supplier<? extends DebugSubscription<?>> subscription, boolean flag) {
        addFlag(subscription.get(), flag);
    }

    /** 将调试订阅标记为仅在开发环境激活。 */
    public void addActiveInDev(DebugSubscription<?> subscription) {
        addFlag(subscription, !FMLEnvironment.production);
    }

    /** 将调试订阅标记为仅在开发环境激活（Supplier 形式）。 */
    public void addActiveInDev(Supplier<? extends DebugSubscription<?>> subscription) {
        addActiveInDev(subscription.get());
    }
}

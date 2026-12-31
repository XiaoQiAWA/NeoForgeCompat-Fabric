package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.color.block.BlockColors;

/**
 * NeoForge 兼容层：创建 {@code BlockModel.Unbaked} 时触发，用于为方块注册特殊模型
 * （在矿车、展示实体、末影人手臂等非放置场景渲染该方块时使用）。
 *
 * <p>在模组事件总线上、模型加载的工作线程触发。</p>
 *
 * <p>适配说明：原版 {@code BuiltInBlockModels.Builder} 与 {@code ModelFactory} 为私有类型，
 * 此处以本事件自有的 {@link ModelFactory} 与注册表列表承载，注册结果由兼容层桥接消费。</p>
 */
public final class RegisterBlockModelsEvent extends Event implements IModBusEvent {
    private final List<Registration> registrations = new ArrayList<>();

    /** 注册给定特殊模型工厂对应的方块。 */
    public void register(ModelFactory factory, Block block) {
        registrations.add(new Registration(factory, block, block));
    }

    /** 注册给定特殊模型工厂对应的两个方块。 */
    public void register(ModelFactory factory, Block blockOne, Block blockTwo) {
        registrations.add(new Registration(factory, blockOne, blockTwo));
    }

    /** {@return 已完成的注册列表，供兼容层桥接消费} */
    public List<Registration> getRegistrations() {
        return registrations;
    }

    /** 一次注册：工厂与其覆盖的方块区间。 */
    public record Registration(ModelFactory factory, Block blockOne, Block blockTwo) {}

    /** 特殊模型工厂；返回值运行时为 {@code BlockModel.Unbaked}。 */
    @FunctionalInterface
    public interface ModelFactory {
        Object create(BlockColors colors, BlockState state);
    }
}

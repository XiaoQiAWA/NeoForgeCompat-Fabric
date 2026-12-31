package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.material.Fluid;

/**
 * NeoForge 兼容层：{@link AbstractBoat} 扩展。
 */
public interface IAbstractBoatExtension {
    private AbstractBoat self() {
        return (AbstractBoat) this;
    }

    /**
     * 该船是否可在给定流体上使用。
     *
     * <p>NeoForge 原版通过 Fluid.supportsBoating 钩子判定；原版 26.4 无此钩子，
     * 兼容层仅水支持划船。</p>
     *
     * @param fluid 流体 Holder
     * @return {@code true} 表示可用
     */
    default boolean canBoatInFluid(Holder<Fluid> fluid) {
        // 兼容层：仅水支持划船（原版 26.4 无 supportsBoating 钩子）
        Holder<Fluid> water = net.minecraft.core.registries.BuiltInRegistries.FLUID
            .get(net.minecraft.world.level.material.FluidIds.WATER)
            .orElse(null);
        return water != null && fluid.is(water);
    }
}

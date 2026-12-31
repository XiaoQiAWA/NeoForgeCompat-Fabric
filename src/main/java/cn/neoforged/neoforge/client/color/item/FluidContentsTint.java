package cn.neoforged.neoforge.client.color.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import cn.neoforged.neoforge.client.fluid.FluidTintSource;
import cn.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.Nullable;

/**
 * Returns the tint color of the fluid contained in the item stack.
 * Notably, this is used internally by {@link DynamicFluidContainerModel}.
 */
public final class FluidContentsTint implements ItemTintSource {
    public static final FluidContentsTint INSTANCE = new FluidContentsTint();
    public static final MapCodec<FluidContentsTint> MAP_CODEC = MapCodec.unit(INSTANCE);

    private FluidContentsTint() {}

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        var fluid = FluidUtil.getFirstStackContained(stack);
        // 兼容层：原版 26.4 的 FluidModel.tintSource 返回 BlockTintSource；FluidTintSource 是其子接口
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(fluid.getFluid().defaultFluidState());
        if (model != null && model.tintSource() instanceof FluidTintSource tintSource) {
            return tintSource.colorAsStack(fluid);
        }
        return -1;
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return MAP_CODEC;
    }
}

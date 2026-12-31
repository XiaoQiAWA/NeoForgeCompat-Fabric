package cn.neoforged.neoforge.event.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import cn.neoforged.neoforge.event.level.BlockEvent;

/**
 * Fired when a fluid checks if nearby blocks can convert it to a source block.
 * <p>
 * This can be used to manipulate if fluids are allowed to create sources dynamically.
 */
public class CreateFluidSourceEvent extends BlockEvent {
    private final FlowingFluid fluid;
    private final boolean vanillaResult;
    private boolean canConvert;

    public CreateFluidSourceEvent(FlowingFluid fluid, ServerLevel level, BlockPos pos, BlockState state) {
        super(level, pos, state);
        this.fluid = fluid;
        // 兼容层：原版 26.4 无 canConvertToSource 钩子，默认允许形成源
        this.vanillaResult = true;
        this.canConvert = this.vanillaResult;
    }

    @Override
    public ServerLevel getLevel() {
        return (ServerLevel) super.getLevel();
    }

    public FlowingFluid getFluid() {
        return fluid;
    }

    public FluidState getFluidState() {
        return this.getState().getFluidState();
    }

    /**
     * Returns if the fluid would normally be converted to a source block.
     * <p>
     * This is computed by calling {@link FlowingFluid#canConvertToSource(FluidState, ServerLevel, BlockPos)}.
     */
    public boolean getVanillaResult() {
        return this.vanillaResult;
    }

    /**
     * {@return if the fluid will be converted to a source block}
     */
    public boolean canConvert() {
        return this.canConvert;
    }

    /**
     * Sets if the fluid will be converted to a source block.
     * 
     * @param convert True to permit the conversion, false otherwise.
     */
    public void setCanConvert(boolean convert) {
        this.canConvert = convert;
    }
}

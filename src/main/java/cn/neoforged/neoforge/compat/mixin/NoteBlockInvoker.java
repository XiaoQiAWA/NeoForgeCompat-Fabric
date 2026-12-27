package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**  访问 {@code NoteBlock#playNote} 的私有方法。 */
@Mixin(net.minecraft.world.level.block.NoteBlock.class)
public interface NoteBlockInvoker {
  @Invoker("playNote")
  void neocompat$playNote(@Nullable Entity source, BlockState state, Level level, BlockPos pos);
}

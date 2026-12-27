package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.CommonHooks;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.level.NoteBlockEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/**  音符盒调音与播放事件。 */
@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {
  @WrapMethod(method = "useWithoutItem")
  private InteractionResult neocompat$useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                                    BlockHitResult hitResult, Operation<InteractionResult> original) {
    if (!level.isClientSide()) {
      int newNote = CommonHooks.onNoteChange(level, pos, state, state.getValue(NoteBlock.NOTE),
          state.cycle(NoteBlock.NOTE).getValue(NoteBlock.NOTE));
      if (newNote == -1) {
        return InteractionResult.FAIL;
      }
      state = state.setValue(NoteBlock.NOTE, newNote);
      level.setBlockAndUpdate(pos, state);
      ((NoteBlockInvoker) this).neocompat$playNote(player, state, level, pos);
      player.awardStat(Stats.TUNE_NOTEBLOCK);
    }
    return InteractionResult.SUCCESS;
  }

  @WrapMethod(method = "triggerEvent")
  private boolean neocompat$triggerEvent(BlockState state, Level level, BlockPos pos, int b0, int b1,
                                         Operation<Boolean> original) {
    NoteBlockEvent.Play event = new NoteBlockEvent.Play(level, pos, state, state.getValue(NoteBlock.NOTE),
        state.getValue(NoteBlock.INSTRUMENT));
    if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
      return false;
    }
    state = state.setValue(NoteBlock.NOTE, event.getVanillaNoteId()).setValue(NoteBlock.INSTRUMENT, event.getInstrument());
    return original.call(state, level, pos, b0, b1);
  }
}

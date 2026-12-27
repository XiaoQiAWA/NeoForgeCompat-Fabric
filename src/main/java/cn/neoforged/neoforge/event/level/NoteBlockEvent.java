package cn.neoforged.neoforge.event.level;

import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：音符盒事件基类。 */
public abstract class NoteBlockEvent extends BlockEvent {
  private int noteId;

  protected NoteBlockEvent(Level world, BlockPos pos, BlockState state, int note) {
    super(world, pos, state);
    this.noteId = note;
  }

  public Note getNote() {
    return Note.fromId(noteId);
  }

  public Octave getOctave() {
    return Octave.fromId(noteId);
  }

  public int getVanillaNoteId() {
    return noteId;
  }

  public void setNote(Note note, Octave octave) {
    Preconditions.checkArgument(octave != Octave.HIGH || note == Note.F_SHARP, "Octave.HIGH is only valid for Note.F_SHARP!");
    this.noteId = note.ordinal() + octave.ordinal() * 12;
  }

  public static class Play extends NoteBlockEvent implements ICancellableEvent {
    private NoteBlockInstrument instrument;

    public Play(Level world, BlockPos pos, BlockState state, int note, NoteBlockInstrument instrument) {
      super(world, pos, state, note);
      this.instrument = instrument;
    }

    public NoteBlockInstrument getInstrument() {
      return instrument;
    }

    public void setInstrument(NoteBlockInstrument instrument) {
      this.instrument = instrument;
    }
  }

  public static class Change extends NoteBlockEvent implements ICancellableEvent {
    private final Note oldNote;
    private final Octave oldOctave;

    public Change(Level world, BlockPos pos, BlockState state, int oldNote, int newNote) {
      super(world, pos, state, newNote);
      this.oldNote = Note.fromId(oldNote);
      this.oldOctave = Octave.fromId(oldNote);
    }

    public Note getOldNote() {
      return oldNote;
    }

    public Octave getOldOctave() {
      return oldOctave;
    }
  }

  public enum Note {
    F_SHARP, G, G_SHARP, A, A_SHARP, B, C, C_SHARP, D, D_SHARP, E, F;

    private static final Note[] values = values();

    static Note fromId(int id) {
      return values[Math.floorMod(id, 12)];
    }
  }

  public enum Octave {
    LOW, MID, HIGH;

    static Octave fromId(int id) {
      return id < 12 ? LOW : id == 24 ? HIGH : MID;
    }
  }
}

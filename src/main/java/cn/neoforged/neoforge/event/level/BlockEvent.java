package cn.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import cn.neoforged.bus.api.Event;
import cn.neoforged.bus.api.ICancellableEvent;
import cn.neoforged.neoforge.common.ItemAbility;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：方块相关事件。 */
public abstract class BlockEvent extends Event {
  private final net.minecraft.world.level.LevelAccessor level;
  private final BlockPos pos;
  private final BlockState state;

  public BlockEvent(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state) {
    this.level = level;
    this.pos = pos;
    this.state = state;
  }

  public net.minecraft.world.level.LevelAccessor getLevel() {
    return level;
  }

  public BlockPos getPos() {
    return pos;
  }

  public BlockState getState() {
    return state;
  }

  /** 玩家破坏方块前触发，可取消以阻止破坏。 */
  public static class BreakEvent extends BlockEvent implements ICancellableEvent {
    @Nullable
    private final Player player;
    private int exp;

    public BreakEvent(Level level, BlockPos pos, BlockState state, @Nullable Player player) {
      super(level, pos, state);
      this.player = player;
      this.exp = -1;
    }

    @Nullable
    public Player getPlayer() {
      return player;
    }

    /** 本次破坏掉落的经验，0 表示不掉落。 */
    public int getExpToDrop() {
      return exp;
    }

    public void setExpToDrop(int exp) {
      this.exp = exp;
    }
  }

  /** 实体放置方块时触发，可取消放置。 */
  public static class EntityPlaceEvent extends BlockEvent implements ICancellableEvent {
    private final cn.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot;
    private final BlockState placedBlock;
    private final BlockState placedAgainst;
    @Nullable
    private final Entity entity;

    public EntityPlaceEvent(cn.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot,
                            BlockState placedAgainst,
                            @Nullable Entity entity) {
      super(blockSnapshot.getLevel(), blockSnapshot.getPos(),
          !(entity instanceof Player) ? blockSnapshot.getState() : blockSnapshot.getCurrentState());
      this.entity = entity;
      this.blockSnapshot = blockSnapshot;
      this.placedBlock = !(entity instanceof Player) ? blockSnapshot.getState() : blockSnapshot.getCurrentState();
      this.placedAgainst = placedAgainst;
    }

    public cn.neoforged.neoforge.common.util.BlockSnapshot getBlockSnapshot() {
      return blockSnapshot;
    }

    @Nullable
    public Entity getEntity() {
      return entity;
    }

    public BlockState getPlacedBlock() {
      return placedBlock;
    }

    public BlockState getPlacedAgainst() {
      return placedAgainst;
    }
  }

  /**  单次放置触发多个方块时的事件，与 NeoForge 的 EntityMultiPlaceEvent 对齐。 */
  public static class EntityMultiPlaceEvent extends EntityPlaceEvent implements ICancellableEvent {
    private final java.util.List<cn.neoforged.neoforge.common.util.BlockSnapshot> blockSnapshots;

    public EntityMultiPlaceEvent(java.util.List<cn.neoforged.neoforge.common.util.BlockSnapshot> blockSnapshots,
                                 BlockState placedAgainst, @Nullable Entity entity) {
      super(blockSnapshots.get(0), placedAgainst, entity);
      this.blockSnapshots = com.google.common.collect.ImmutableList.copyOf(blockSnapshots);
    }

    public java.util.List<cn.neoforged.neoforge.common.util.BlockSnapshot> getReplacedBlockSnapshots() {
      return blockSnapshots;
    }
  }

  /** (Freecode) 兼容层：方块变化后通知相邻方块时触发，可取消以阻止通知。 */
  public static class NeighborNotifyEvent extends BlockEvent implements ICancellableEvent {
    private final java.util.EnumSet<net.minecraft.core.Direction> notifiedSides;
    private final boolean forceRedstoneUpdate;

    public NeighborNotifyEvent(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state,
                               java.util.EnumSet<net.minecraft.core.Direction> notifiedSides, boolean forceRedstoneUpdate) {
      super(level, pos, state);
      this.notifiedSides = notifiedSides;
      this.forceRedstoneUpdate = forceRedstoneUpdate;
    }

    public java.util.EnumSet<net.minecraft.core.Direction> getNotifiedSides() {
      return notifiedSides;
    }

    public boolean getForceRedstoneUpdate() {
      return forceRedstoneUpdate;
    }
  }

  /** (Freecode) 26.4: 流体与流体（或水源）相遇生成新方块时触发，可改写新方块状态。 */
  public static class FluidPlaceBlockEvent extends BlockEvent {
    private final BlockPos liquidPos;
    private BlockState newState;

    public FluidPlaceBlockEvent(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos liquidPos,
                                BlockState originalState, BlockState newState) {
      super(level, pos, originalState);
      this.liquidPos = liquidPos;
      this.newState = newState;
    }

    public BlockPos getLiquidPos() {
      return liquidPos;
    }

    public BlockState getNewState() {
      return newState;
    }

    public void setNewState(BlockState newState) {
      this.newState = newState;
    }
  }

  /**  工具右键改变方块状态前触发，可取消或修改最终状态。 */
  public static class BlockToolModificationEvent extends BlockEvent implements ICancellableEvent {
    private final UseOnContext context;
    private final ItemAbility itemAbility;
    private final boolean simulate;
    private BlockState state;

    public BlockToolModificationEvent(BlockState originalState, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
      super(context.getLevel(), context.getClickedPos(), originalState);
      this.context = context;
      this.state = originalState;
      this.itemAbility = itemAbility;
      this.simulate = simulate;
    }

    @Nullable
    public Player getPlayer() {
      return this.context.getPlayer();
    }

    public ItemStack getHeldItemStack() {
      return this.context.getItemInHand();
    }

    public ItemAbility getItemAbility() {
      return this.itemAbility;
    }

    public boolean isSimulated() {
      return this.simulate;
    }

    public UseOnContext getContext() {
      return this.context;
    }

    public void setFinalState(@Nullable BlockState finalState) {
      this.state = finalState;
    }

    @Nullable
    public BlockState getFinalState() {
      return this.state;
    }

    @Override
    public BlockState getState() {
      return this.state;
    }
  }
}

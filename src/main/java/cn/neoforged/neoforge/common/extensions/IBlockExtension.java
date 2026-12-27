package cn.neoforged.neoforge.common.extensions;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import cn.neoforged.neoforge.common.ItemAbilities;
import cn.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 兼容层：注入到 {@link Block} 的扩展。
 *
 * <p> 按 NeoForge 26.4 的签名补齐 Zeta 与匠魂需要的方块扩展方法。</p>
 */
public interface IBlockExtension {
  private Block self() {
    return (Block) this;
  }

  default float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return self().getFriction();
  }

  default boolean hasDynamicLightEmission(BlockState state) {
    return false;
  }

  default int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
    return state.getLightEmission();
  }

  default boolean ignitedByLava(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    return state.ignitedByLava();
  }

  default boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
    return state.is(BlockTags.CLIMBABLE);
  }

  default boolean makesOpenTrapdoorAboveClimbable(BlockState state, LevelReader level, BlockPos pos, BlockState trapdoorState) {
    return state.getBlock() instanceof LadderBlock && state.getValue(LadderBlock.FACING) == trapdoorState.getValue(TrapDoorBlock.FACING);
  }

  default boolean isBurning(BlockState state, BlockGetter level, BlockPos pos) {
    return self() == Blocks.FIRE || self() == Blocks.LAVA;
  }

  default ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, @Nullable Player player) {
    return new ItemStack(state.getBlock().asItem());
  }

  default TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
    return TriState.DEFAULT;
  }

  default boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
    if (state.getBlock() instanceof FarmlandBlock) {
      return state.getValue(FarmlandBlock.MOISTURE) > 0;
    }
    return false;
  }

  default int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity,
                         @Nullable Entity breaker, ItemStack tool) {
    return 0;
  }

  default BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
    return state.rotate(direction);
  }

  default float getEnchantPowerBonus(BlockState state, BlockGetter level, BlockPos pos) {
    return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1 : 0;
  }

  default void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {
  }

  default boolean shouldCheckWeakPower(BlockState state, SignalGetter level, BlockPos pos, Direction side) {
    return state.isRedstoneConductor(level, pos);
  }

  default boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
    return false;
  }

  default Optional<ResourceKey<BlockSoundSet>> getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return state.getSounds();
  }

  @Nullable
  default Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
    if (self() instanceof BeaconBeamBlock block) {
      return block.getColor();
    }
    return null;
  }

  @Nullable
  default PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
    return null;
  }

  default boolean isSlimeBlock(BlockState state) {
    return state.getBlock() == Blocks.SLIME_BLOCK;
  }

  default boolean isStickyBlock(BlockState state) {
    return state.getBlock() == Blocks.SLIME_BLOCK || state.getBlock() == Blocks.HONEY_BLOCK;
  }

  default boolean canStickTo(BlockState state, BlockState other) {
    if (state.getBlock() == Blocks.HONEY_BLOCK && other.getBlock() == Blocks.SLIME_BLOCK) {
      return false;
    }
    if (state.getBlock() == Blocks.SLIME_BLOCK && other.getBlock() == Blocks.HONEY_BLOCK) {
      return false;
    }
    return isStickyBlock(state) || isStickyBlock(other);
  }

  default boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    return getFireSpreadSpeed(state, level, pos, direction) > 0;
  }

  default int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
      return 0;
    }
    return ((FireBlock) Blocks.FIRE).getIgniteOdds(state);
  }

  default int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
    if (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED)) {
      return 0;
    }
    return ((FireBlock) Blocks.FIRE).getBurnOdds(state);
  }

  default boolean collisionExtendsVertically(BlockState state, BlockGetter level, BlockPos pos, Entity collidingEntity) {
    return state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || self() instanceof FenceGateBlock;
  }

  default boolean shouldDisplayFluidOverlay(BlockState state, BlockAndLightGetter level, BlockPos pos, FluidState fluidState) {
    return state.getBlock() instanceof HalfTransparentBlock || state.getBlock() instanceof LeavesBlock;
  }

  @Nullable
  default BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
    ItemStack itemStack = context.getItemInHand();
    if (!((IItemStackExtension) (Object) itemStack).canPerformAction(itemAbility)) {
      return null;
    }

    if (ItemAbilities.SHEARS_TRIM == itemAbility) {
      if (state.getBlock() instanceof GrowingPlantHeadBlock growingPlant && !growingPlant.isMaxAge(state)) {
        if (!simulate) {
          context.getLevel().playSound(context.getPlayer(), context.getClickedPos(), SoundEvents.GROWING_PLANT_CROP,
              SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return growingPlant.getMaxAgeState(state);
      }
    } else if (ItemAbilities.FIRESTARTER_LIGHT == itemAbility) {
      if (CampfireBlock.canLight(state) || CandleBlock.canLight(state) || CandleCakeBlock.canLight(state)) {
        return state.setValue(BlockStateProperties.LIT, true);
      }
    }

    return null;
  }

  default boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
    return state.is(Blocks.SCAFFOLDING);
  }

  /** 该方块对实体的弹跳恢复系数。默认沿用原版方块属性（普通方块为 0）。 */
  default float getBounceRestitution() {
    return self().getBounceRestitution();
  }

  default float getBounceRestitution(Level level, BlockPos pos, BlockState blockState, Entity entity) {
    return self().getBounceRestitution();
  }

  @Nullable
  default PushReaction getPistonPushReaction(BlockState state) {
    return null;
  }

  default void onBlockPlacedBy(BlockPlaceContext context, Level level, BlockPos pos, BlockState state,
                               @Nullable Player player, ItemStack stack) {
  }
}

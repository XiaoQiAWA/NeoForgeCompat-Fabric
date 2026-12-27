package cn.neoforged.neoforge.common.extensions;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import cn.neoforged.neoforge.common.ItemAbility;
import cn.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge 兼容层：注入到 {@link BlockState} 的扩展。
 *
 * <p> 按 NeoForge 26.4 的签名补齐 Zeta 与匠魂需要的方块状态扩展方法，
 * 默认实现统一转发到方块级 {@link IBlockExtension}。</p>
 */
public interface IBlockStateExtension {
  private BlockState self() {
    return (BlockState) this;
  }

  private IBlockExtension block() {
    return (IBlockExtension) self().getBlock();
  }

  default float getFriction(LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return block().getFriction(self(), level, pos, entity);
  }

  default boolean hasDynamicLightEmission() {
    return block().hasDynamicLightEmission(self());
  }

  default int getLightEmission(BlockGetter level, BlockPos pos) {
    return block().getLightEmission(self(), level, pos);
  }

  default boolean ignitedByLava(BlockGetter level, BlockPos pos, Direction face) {
    return block().ignitedByLava(self(), level, pos, face);
  }

  default boolean isLadder(LevelReader level, BlockPos pos, LivingEntity entity) {
    return block().isLadder(self(), level, pos, entity);
  }

  default boolean makesOpenTrapdoorAboveClimbable(LevelReader level, BlockPos pos, BlockState trapdoorState) {
    return block().makesOpenTrapdoorAboveClimbable(self(), level, pos, trapdoorState);
  }

  default ItemStack getCloneItemStack(BlockPos pos, LevelReader level, boolean includeData, Player player) {
    return block().getCloneItemStack(level, pos, self(), includeData, player);
  }

  default TriState canSustainPlant(BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
    return block().canSustainPlant(self(), level, soilPosition, facing, plant);
  }

  default boolean isFertile(BlockGetter level, BlockPos pos) {
    return block().isFertile(self(), level, pos);
  }

  default int getExpDrop(LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity,
                         @Nullable Entity breaker, ItemStack tool) {
    return block().getExpDrop(self(), level, pos, blockEntity, breaker, tool);
  }

  default BlockState rotate(LevelAccessor level, BlockPos pos, Rotation direction) {
    return block().rotate(self(), level, pos, direction);
  }

  default float getEnchantPowerBonus(LevelReader level, BlockPos pos) {
    return block().getEnchantPowerBonus(self(), level, pos);
  }

  default void onNeighborChange(LevelReader level, BlockPos pos, BlockPos neighbor) {
    block().onNeighborChange(self(), level, pos, neighbor);
  }

  default boolean shouldCheckWeakPower(SignalGetter level, BlockPos pos, Direction side) {
    return block().shouldCheckWeakPower(self(), level, pos, side);
  }

  default boolean getWeakChanges(LevelReader level, BlockPos pos) {
    return block().getWeakChanges(self(), level, pos);
  }

  default Optional<ResourceKey<BlockSoundSet>> getSoundsKey(LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return block().getSounds(self(), level, pos, entity);
  }

  default Optional<Holder<BlockSoundSet>> getSoundsAsHolder(LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return getSoundsKey(level, pos, entity).flatMap(level.registryAccess()::get);
  }

  default BlockSoundSet getSounds(LevelReader level, BlockPos pos, @Nullable Entity entity) {
    return getSoundsAsHolder(level, pos, entity).map(Holder::value).orElse(BlockSoundSet.EMPTY);
  }

  @Nullable
  default Integer getBeaconColorMultiplier(LevelReader level, BlockPos pos, BlockPos beacon) {
    return block().getBeaconColorMultiplier(self(), level, pos, beacon);
  }

  @Nullable
  default PathType getBlockPathType(BlockGetter level, BlockPos pos, @Nullable Mob mob) {
    return block().getBlockPathType(self(), level, pos, mob);
  }

  default boolean isSlimeBlock() {
    return block().isSlimeBlock(self());
  }

  default boolean isStickyBlock() {
    return block().isStickyBlock(self());
  }

  default boolean canStickTo(BlockState other) {
    return block().canStickTo(self(), other);
  }

  default boolean isFlammable(BlockGetter level, BlockPos pos, Direction face) {
    return block().isFlammable(self(), level, pos, face);
  }

  default int getFireSpreadSpeed(BlockGetter level, BlockPos pos, Direction face) {
    return block().getFireSpreadSpeed(self(), level, pos, face);
  }

  default int getFlammability(BlockGetter level, BlockPos pos, Direction face) {
    return block().getFlammability(self(), level, pos, face);
  }

  default boolean isBurning(BlockGetter level, BlockPos pos) {
    return block().isBurning(self(), level, pos);
  }

  default boolean collisionExtendsVertically(BlockGetter level, BlockPos pos, Entity collidingEntity) {
    return block().collisionExtendsVertically(self(), level, pos, collidingEntity);
  }

  default boolean shouldDisplayFluidOverlay(BlockAndLightGetter level, BlockPos pos, FluidState fluidState) {
    return block().shouldDisplayFluidOverlay(self(), level, pos, fluidState);
  }

  @Nullable
  default BlockState getToolModifiedState(UseOnContext context, ItemAbility itemAbility, boolean simulate) {
    BlockState eventState = EventHooks.onToolUse(self(), context, itemAbility, simulate);
    return eventState != self() ? eventState : block().getToolModifiedState(self(), context, itemAbility, simulate);
  }

  default boolean isScaffolding(LivingEntity entity) {
    return block().isScaffolding(self(), entity.level(), entity.blockPosition(), entity);
  }

  default float getBounceRestitution(Level level, BlockPos pos, Entity entity) {
    return block().getBounceRestitution(level, pos, self(), entity);
  }
}

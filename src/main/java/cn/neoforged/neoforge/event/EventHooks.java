package cn.neoforged.neoforge.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.common.util.BlockSnapshot;
import cn.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.event.level.ExplosionEvent;
import cn.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** NeoForge 兼容层：原版逻辑钩子。 */
public final class EventHooks {
  private EventHooks() {
  }

  /** 新液体源是否允许形成。Mantle 的反转流体保持水类行为。 */
  public static boolean canCreateFluidSource(Fluid fluid, ServerLevel level, BlockPos pos, BlockState state) {
    return true;
  }

  /** 玩家销毁物品时广播 {@code PlayerDestroyItemEvent}。 */
  public static void onPlayerDestroyItem(Player player, ItemStack stack, InteractionHand hand) {
    cn.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent event =
        new cn.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent(player, stack, hand);
    NeoForge.EVENT_BUS.post(event);
  }

  /** 物品使用完成时广播 {@code LivingEntityUseItemEvent.Finish}，返回事件改写后的结果物品。 */
  public static ItemStack onItemUseFinish(LivingEntity entity, ItemStack item, int duration, ItemStack result) {
    cn.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish event =
        new cn.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish(entity, item, duration, result);
    NeoForge.EVENT_BUS.post(event);
    return event.getResultStack();
  }

  /** 爆炸开始；返回 true 表示事件被取消，调用方应中止爆炸。 */
  public static boolean onExplosionStart(Level level, Explosion explosion) {
    ExplosionEvent.Start event = new ExplosionEvent.Start(level, explosion);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled();
  }

  /** 爆炸计算完成，允许参与者修改受影响实体与方块列表。 */
  public static void onExplosionDetonate(Level level, Explosion explosion, List<Entity> entities, List<BlockPos> affectedBlocks) {
    NeoForge.EVENT_BUS.post(new ExplosionEvent.Detonate(level, explosion, entities, affectedBlocks));
  }

  /** 计算爆炸对实体的击退速度，可被参与者改写或取消。 */
  public static Vec3 getExplosionKnockback(Level level, Explosion explosion, Entity entity, Vec3 defaultKnockback,
                                           List<BlockPos> affectedBlocks) {
    ExplosionKnockbackEvent event = new ExplosionKnockbackEvent(explosion, entity, defaultKnockback, affectedBlocks);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled() ? Vec3.ZERO : event.getKnockbackVelocity();
  }

  /** 玩家能否采集该方块，默认使用原版工具判定。 */
  public static boolean doPlayerHarvestCheck(Player player, BlockState state, BlockGetter level, BlockPos pos) {
    PlayerEvent.HarvestCheck event = new PlayerEvent.HarvestCheck(player, state, level, pos,
      player.hasCorrectToolForDrops(state));
    NeoForge.EVENT_BUS.post(event);
    return event.canHarvest();
  }

  /**  26.4: 广播挖掘速度事件，供自定义挖掘速度计算使用。 */
  public static float getBreakSpeed(Player player, BlockState state, float speed, @Nullable BlockPos pos) {
    PlayerEvent.BreakSpeed event = new PlayerEvent.BreakSpeed(player, state, speed, pos);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled() ? 0.0F : event.getNewSpeed();
  }

  /** 玩家合成完成事件，返回可能被参与者替换的结果物品。 */
  public static ItemStack firePlayerCraftingEvent(Player player, ItemStack crafted, Container craftMatrix) {
    PlayerEvent.ItemCraftedEvent event = new PlayerEvent.ItemCraftedEvent(player, crafted, craftMatrix);
    NeoForge.EVENT_BUS.post(event);
    return event.getCrafting();
  }

  /** 拉弓事件，返回非 {@code null} 表示参与者接管了本次交互。 */
  @Nullable
  public static InteractionResult onArrowNock(ItemStack item, Level level, Player player, InteractionHand hand, boolean hasAmmo) {
    cn.neoforged.neoforge.event.entity.player.ArrowNockEvent event =
      new cn.neoforged.neoforge.event.entity.player.ArrowNockEvent(player, item, hand, level, hasAmmo);
    NeoForge.EVENT_BUS.post(event);
    return event.getAction();
  }

  /** 松弓事件，返回最终的蓄力时间（0 表示取消发射）。 */
  public static int onArrowLoose(ItemStack item, Level level, Player player, int charge, boolean hasAmmo) {
    cn.neoforged.neoforge.event.entity.player.ArrowLooseEvent event =
      new cn.neoforged.neoforge.event.entity.player.ArrowLooseEvent(player, item, level, charge, hasAmmo);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled() ? 0 : event.getCharge();
  }

  /** 弹射物命中事件，返回 {@code true} 表示命中已被处理，调用方应终止原版逻辑。 */
  public static boolean onProjectileImpact(Projectile projectile, HitResult result) {
    ProjectileImpactEvent event = new ProjectileImpactEvent(projectile, result);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled();
  }

  /** 实体 tick 前广播可取消的 {@code EntityTickEvent.Pre}。 */
  public static cn.neoforged.neoforge.event.tick.EntityTickEvent.Pre fireEntityTickPre(Entity entity) {
    var event = new cn.neoforged.neoforge.event.tick.EntityTickEvent.Pre(entity);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 实体 tick 后广播 {@code EntityTickEvent.Post}。 */
  public static void fireEntityTickPost(Entity entity) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.tick.EntityTickEvent.Post(entity));
  }

  /** 玩家 tick 前广播 {@code PlayerTickEvent.Pre}。 */
  public static void firePlayerTickPre(Player player) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.tick.PlayerTickEvent.Pre(player));
  }

  /** 玩家 tick 后广播 {@code PlayerTickEvent.Post}。 */
  public static void firePlayerTickPost(Player player) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
  }

  /** 移除状态效果前广播可取消的 {@code MobEffectEvent.Remove}；返回 true 表示取消移除。 */
  public static boolean onEffectRemoved(LivingEntity entity, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove(entity, effect)).isCanceled();
  }

  /** 移除状态效果前广播可取消的 {@code MobEffectEvent.Remove}；返回 true 表示取消移除。 */
  public static boolean onEffectRemoved(LivingEntity entity, net.minecraft.world.effect.MobEffectInstance effectInstance) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove(entity, effectInstance)).isCanceled();
  }

  /** 传送命令执行前广播 {@code EntityTeleportEvent.TeleportCommand}。 */
  public static cn.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand onEntityTeleportCommand(
      Entity entity, ServerLevel targetLevel, double targetX, double targetY, double targetZ) {
    var event = new cn.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand(
        entity, targetLevel, targetX, targetY, targetZ);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 随机分散命令传送前广播 {@code EntityTeleportEvent.SpreadPlayersCommand}。 */
  public static cn.neoforged.neoforge.event.entity.EntityTeleportEvent.SpreadPlayersCommand onEntityTeleportSpreadPlayersCommand(
      Entity entity, ServerLevel targetLevel, double targetX, double targetY, double targetZ) {
    var event = new cn.neoforged.neoforge.event.entity.EntityTeleportEvent.SpreadPlayersCommand(
        entity, targetLevel, targetX, targetY, targetZ);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 末影人与潜影贝随机传送前广播 {@code EntityTeleportEvent.EnderEntity}。 */
  public static cn.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity onEnderTeleport(
      LivingEntity entity, double targetX, double targetY, double targetZ) {
    var event = new cn.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderEntity(
        entity, targetX, targetY, targetZ);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 末影珍珠落地时广播 {@code EntityTeleportEvent.EnderPearl}。 */
  public static cn.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl onEnderPearlLand(
      ServerPlayer entity, double targetX, double targetY, double targetZ, ThrownEnderpearl pearlEntity,
      float attackDamage, @Nullable HitResult hitResult) {
    var event = new cn.neoforged.neoforge.event.entity.EntityTeleportEvent.EnderPearl(
        entity, targetX, targetY, targetZ, pearlEntity, attackDamage, hitResult);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 消耗物品触发随机传送前广播 {@code EntityTeleportEvent.ItemConsumption}。 */
  public static cn.neoforged.neoforge.event.entity.EntityTeleportEvent.ItemConsumption onItemConsumptionTeleport(
      LivingEntity entity, ItemStack itemStack, double targetX, double targetY, double targetZ) {
    var event = new cn.neoforged.neoforge.event.entity.EntityTeleportEvent.ItemConsumption(
        entity, itemStack, targetX, targetY, targetZ);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 生物放置方块前的事件，返回 {@code true} 表示取消放置。 */
  public static boolean onBlockPlace(Entity entity, BlockSnapshot blockSnapshot, Direction direction) {
    BlockState placedAgainst = blockSnapshot.getLevel() == null ? Blocks.AIR.defaultBlockState()
        : blockSnapshot.getLevel().getBlockState(blockSnapshot.getPos().relative(direction.getOpposite()));
    cn.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent event =
      new cn.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent(blockSnapshot, placedAgainst, entity);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled();
  }
/**  工具改造方块前广播 {@code BlockEvent.BlockToolModificationEvent}。 */
  @Nullable
  public static BlockState onToolUse(BlockState originalState, net.minecraft.world.item.context.UseOnContext context,
                                     cn.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate) {
    cn.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent event =
        new cn.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent(originalState, context, itemAbility, simulate);
    NeoForge.EVENT_BUS.post(event);
    return event.isCanceled() ? null : event.getFinalState();
  }

  /**  骨粉使用前广播 {@code BonemealEvent}。 */
  public static cn.neoforged.neoforge.event.entity.player.BonemealEvent fireBonemealEvent(
      @Nullable Player player, Level level, BlockPos pos, BlockState state,
      net.minecraft.world.level.block.BonemealSource source, ItemStack stack) {
    var event = new cn.neoforged.neoforge.event.entity.player.BonemealEvent(player, level, pos, state, source, stack);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /**  掉落物拾取前广播 {@code ItemEntityPickupEvent.Pre}。 */
  public static cn.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre fireItemPickupPre(
      net.minecraft.world.entity.item.ItemEntity itemEntity, Player player) {
    var event = new cn.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Pre(player, itemEntity);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /**  掉落物拾取后广播 {@code ItemEntityPickupEvent.Post}。 */
  public static void fireItemPickupPost(net.minecraft.world.entity.item.ItemEntity itemEntity, Player player, ItemStack originalCopy) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent.Post(player, itemEntity, originalCopy));
  }

  /**  动物驯服前广播可取消的 {@code AnimalTameEvent}；返回 true 表示取消。 */
  public static boolean onAnimalTame(net.minecraft.world.entity.animal.Animal animal, Player tamer) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.AnimalTameEvent(animal, tamer)).isCanceled();
  }

  /**  生物破坏行为判定，广播 {@code EntityMobGriefingEvent}。 */
  public static boolean canEntityGrief(ServerLevel level, @Nullable Entity entity) {
    if (entity == null) {
      return level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);
    }
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.EntityMobGriefingEvent(level, entity)).canGrief();
  }

  /**  生物转换前广播可取消的 {@code LivingConversionEvent.Pre}。 */
  public static boolean canLivingConvert(LivingEntity entity, net.minecraft.world.entity.EntityType<? extends LivingEntity> outcome,
                                         java.util.function.Consumer<Integer> timer) {
    return !NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingConversionEvent.Pre(entity, outcome, timer)).isCanceled();
  }

  /**  生物转换完成后广播 {@code LivingConversionEvent.Post}。 */
  public static void onLivingConvert(LivingEntity entity, LivingEntity outcome) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingConversionEvent.Post(entity, outcome));
  }

  /**  兼容层：通知相邻方块前广播可取消的 NeighborNotifyEvent。 */
  public static cn.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent onNeighborNotify(
      net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state,
      java.util.EnumSet<net.minecraft.core.Direction> notifiedSides, boolean forceRedstoneUpdate) {
    cn.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent event =
        new cn.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent(level, pos, state, notifiedSides, forceRedstoneUpdate);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /**  26.4: 流体相遇生成新方块（圆石/黑曜石等）时广播事件，返回改写后的新状态。 */
  public static BlockState fireFluidPlaceBlockEvent(net.minecraft.world.level.LevelAccessor level, BlockPos pos,
                                                    BlockPos liquidPos, BlockState newState) {
    cn.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent event =
        new cn.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent(level, pos, liquidPos, level.getBlockState(pos), newState);
    NeoForge.EVENT_BUS.post(event);
    return event.getNewState();
  }

  /**
   * 查询附魔等级并广播 {@code GetEnchantmentLevelEvent}，允许模组修改特定物品的附魔等级。
   *
   * @param level 原始附魔等级
   * @param stack 被查询的物品实例
   * @param ench  被查询的附魔
   * @return 事件处理后的附魔等级
   */
  public static int getEnchantmentLevelSpecific(int level, net.minecraft.world.item.ItemInstance stack,
                                                net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> ench) {
    var enchantments = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(
        net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
    enchantments.set(ench, level);
    var event = new cn.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent(
        stack, enchantments, ench, null);
    NeoForge.EVENT_BUS.post(event);
    return enchantments.getLevel(ench);
  }
}

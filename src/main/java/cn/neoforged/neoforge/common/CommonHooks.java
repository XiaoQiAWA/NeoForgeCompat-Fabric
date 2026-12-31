package cn.neoforged.neoforge.common;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import cn.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import cn.neoforged.neoforge.event.entity.player.PlayerEvent;
import cn.neoforged.neoforge.event.entity.player.SweepAttackEvent;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：原版行为钩子。 */
public final class CommonHooks {
  private CommonHooks() {
  }

  /**
   * 投掷物品。兼容层没有 {@code ItemTossEvent}，因此直接走原版丢弃逻辑。
   */
  @Nullable
  public static ItemEntity onPlayerTossEvent(Player player, ItemStack item, boolean thrownFromHand, Prediction prediction) {
    return player.drop(item, thrownFromHand, prediction);
  }

  public static boolean onPlayerAttackTarget(Player player, Entity target) {
    return true;
  }

  /** 右键方块：构造并广播 {@code PlayerInteractEvent.RightClickBlock}。 */
  public static cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock onRightClickBlock(
      Player player, net.minecraft.world.InteractionHand hand, net.minecraft.core.BlockPos pos,
      net.minecraft.world.phys.BlockHitResult hitResult) {
    var event = new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock(player, hand, pos, hitResult);
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 广播暴击事件，返回可修改的事件实例。 */
  public static CriticalHitEvent fireCriticalHit(Player player, Entity target, boolean critical, float damageMultiplier) {
    CriticalHitEvent event = new CriticalHitEvent(player, target, damageMultiplier, critical);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 广播横扫事件。 */
  public static SweepAttackEvent fireSweepAttack(Player player, Entity target, boolean sweeping) {
    SweepAttackEvent event = new SweepAttackEvent(player, target, sweeping);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 当前正在合成站等 GUI 中操作的玩家，供原版配方逻辑读取。 */
  private static final ThreadLocal<Player> CRAFTING_PLAYER = new ThreadLocal<>();

  public static void setCraftingPlayer(@Nullable Player player) {
    if (player == null) {
      CRAFTING_PLAYER.remove();
    } else {
      CRAFTING_PLAYER.set(player);
    }
  }

  @Nullable
  public static Player getCraftingPlayer() {
    return CRAFTING_PLAYER.get();
  }

  /**
   * 应用 NeoForge 追加的属性（例如怪物可破坏方块等通用属性桥接）。
   *
   * <p>Fabric 兼容层在注册阶段统一处理原版实体属性，此处仅保留钩子。</p>
   */
  public static void modifyAttributes() {
  }

  /**
   * NeoForge 兼容层：按依赖图拓扑排序并校验环依赖。
   *
   * <p>NeoForge 原版用泛型 Graph；兼容层用 Guava MutableGraph 实现同样的排序语义。</p>
   *
   * @param graph           依赖图（边 a→b 表示 a 依赖 b）
   * @param values          参与排序的节点集合
   * @param typeDescription 类型描述（错误信息用）
   * @param valuePrinter    节点打印函数（错误信息用）
   * @return 拓扑排序后的节点列表
   */
  public static <T> java.util.List<T> sortGraphChecked(com.google.common.graph.MutableGraph<T> graph,
                                                        java.util.Collection<T> values, String typeDescription,
                                                        java.util.function.Function<T, ?> valuePrinter) {
    // Kahn 算法：入度为 0 的节点先输出
    java.util.Map<T, Integer> inDegree = new java.util.HashMap<>();
    for (T node : values) {
      inDegree.put(node, 0);
    }
    for (T node : values) {
      for (T successor : graph.successors(node)) {
        if (inDegree.containsKey(successor)) {
          inDegree.merge(successor, 1, Integer::sum);
        }
      }
    }
    java.util.List<T> result = new java.util.ArrayList<>();
    java.util.Deque<T> ready = new java.util.ArrayDeque<>();
    for (T node : values) {
      if (inDegree.getOrDefault(node, 0) == 0) {
        ready.add(node);
      }
    }
    while (!ready.isEmpty()) {
      T node = ready.pollFirst();
      result.add(node);
      for (T successor : graph.successors(node)) {
        if (inDegree.containsKey(successor) && inDegree.merge(successor, -1, Integer::sum) == 0) {
          ready.add(successor);
        }
      }
    }
    if (result.size() != values.size()) {
      throw new IllegalStateException("Cycle detected in " + typeDescription + " graph");
    }
    return result;
  }

  /** 查询活体实体的弹药，并广播 {@code LivingGetProjectileEvent}。 */
  public static ItemStack getProjectile(net.minecraft.world.entity.LivingEntity living,
                                        ItemStack projectileWeapon, ItemStack ammo) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent(living, projectileWeapon, ammo);
    cn.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
    return event.getProjectileItemStack();
  }

  /** 玩家破坏方块的实际移除逻辑，等价于 NeoForge 的 {@code BlockState#onDestroyedByPlayer}。 */
  public static boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                            ItemStack toolStack, boolean willHarvest) {
    FluidState fluid = level.getFluidState(pos);
    if (level.isClientSide()) {
      // 客户端按 MultiPlayerGameMode#destroyBlock 的方式写回液体方块
      return level.setBlock(pos, fluid.createLegacyBlock(), 11);
    }
    // 服务端按 ServerPlayerGameMode#destroyBlock 的方式直接移除
    return level.removeBlock(pos, false);
  }

  /** 是否可以把状态效果施加到生物上：先广播 {@code MobEffectEvent.Applicable}，再回退到原版判定。 */
  public static boolean canMobEffectBeApplied(net.minecraft.world.entity.LivingEntity living,
                                              net.minecraft.world.effect.MobEffectInstance effect,
                                              @Nullable Entity source) {
    var event = new cn.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable(living, effect, source);
    NeoForge.EVENT_BUS.post(event);
    return event.getApplicationResult();
  }

  /** 伤害流程：护甲/附魔减伤后广播 {@code LivingDamageEvent.Pre}，返回可修改的最终伤害。 */
  public static float onLivingDamagePre(net.minecraft.world.entity.LivingEntity entity,
                                        cn.neoforged.neoforge.common.damagesource.DamageContainer container) {
    return NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre(entity, container)).getNewDamage();
  }

  /** 伤害流程：生命值结算后广播 {@code LivingDamageEvent.Post}。 */
  public static void onLivingDamagePost(net.minecraft.world.entity.LivingEntity entity,
                                        cn.neoforged.neoforge.common.damagesource.DamageContainer container) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post(entity, container));
  }

  /** 生物起跳时广播 {@code LivingEvent.LivingJumpEvent}。 */
  public static void onLivingJump(net.minecraft.world.entity.LivingEntity entity) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent(entity));
  }

  /** 实体可见度倍率：广播 {@code LivingVisibilityEvent} 并返回钳制后的最终倍率。 */
  public static double getEntityVisibilityMultiplier(net.minecraft.world.entity.LivingEntity entity,
                                                     @Nullable Entity lookingEntity, double visibilityMultiplier) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingEvent.LivingVisibilityEvent(entity, lookingEntity, visibilityMultiplier);
    NeoForge.EVENT_BUS.post(event);
    return Math.clamp(event.getVisibilityModifier(), 0.0D, 10.0D);
  }

  /** 生物落地事件，允许参与者改写坠落距离与伤害倍率。 */
  public static cn.neoforged.neoforge.event.entity.living.LivingFallEvent onLivingFall(
      net.minecraft.world.entity.LivingEntity entity, double distance, float damageMultiplier) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingFallEvent(entity, distance, damageMultiplier);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 玩家破坏方块前的可取消事件。 */
  public static cn.neoforged.neoforge.event.level.BlockEvent.BreakEvent fireBlockBreak(
      Level level, net.minecraft.world.level.GameType gameType, Player player, BlockPos pos, BlockState state) {
    var event = new cn.neoforged.neoforge.event.level.BlockEvent.BreakEvent(level, pos, state, player);
    NeoForge.EVENT_BUS.post(event);
    return event;
  }

  /** 右键空气点击（主副手各触发一次 RightClickEmpty）。 */
  public static void onEmptyClick(Player player, net.minecraft.world.InteractionHand hand) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickEmpty(player, hand));
  }

  /** 左键空气点击。 */
  public static void onEmptyLeftClick(Player player) {
    NeoForge.EVENT_BUS.post(new cn.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty(player));
  }

  /** 玩家击杀实体的战利品事件由 {@link cn.neoforged.neoforge.event.EventHooks} 处理，这里保持空实现占位。 */
  public static void onPlayerDestroyItem(Player player, ItemStack stack, net.minecraft.world.InteractionHand hand) {
    cn.neoforged.neoforge.event.EventHooks.onPlayerDestroyItem(player, stack, hand);
  }

  /** 生物切换攻击目标前广播 {@code LivingChangeTargetEvent}。 */
  public static cn.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent onLivingChangeTarget(
      net.minecraft.world.entity.@Nullable LivingEntity entity, net.minecraft.world.entity.@Nullable LivingEntity newTarget,
      cn.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.ILivingTargetType targetType) {
    var event = new cn.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent(entity, newTarget, targetType);
    cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge.post(event);
    return event;
  }

  /**
   *  铁砧结果计算后广播 {@code AnvilUpdateEvent}。
   * 需要菜单实现 {@link cn.neoforged.neoforge.compat.AnvilMenuExt} 以读写费用与材料数量。
   */
  public static void onAnvilUpdate(net.minecraft.world.inventory.AnvilMenu menu, ItemStack leftInput, ItemStack rightInput,
                                   net.minecraft.world.Container resultSlot, @Nullable String name, Player player) {
    cn.neoforged.neoforge.compat.AnvilMenuExt ext = (cn.neoforged.neoforge.compat.AnvilMenuExt) menu;
    if (!leftInput.isEmpty()) {
      var event = new cn.neoforged.neoforge.event.AnvilUpdateEvent(leftInput, rightInput, name, resultSlot.getItem(0),
          ext.neocompat$getCost(), ext.neocompat$getRepairItemCountCost(), player);
      if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
        resultSlot.setItem(0, ItemStack.EMPTY);
        ext.neocompat$setCost(0);
        ext.neocompat$setRepairItemCountCost(0);
        return;
      }
      resultSlot.setItem(0, event.getOutput());
      ext.neocompat$setCost(event.getXpCost());
      ext.neocompat$setRepairItemCountCost(event.getMaterialCost());
    }
  }

  /**  音符盒调音时广播 {@code NoteBlockEvent.Change}；返回 -1 表示取消。 */
  public static int onNoteChange(Level level, BlockPos pos, BlockState state, int oldNote, int newNote) {
    var event = new cn.neoforged.neoforge.event.level.NoteBlockEvent.Change(level, pos, state, oldNote, newNote);
    if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
      return -1;
    }
    return event.getVanillaNoteId();
  }
}
